import numpy as np
import matplotlib.pyplot as plt
from matplotlib.colors import LightSource
from mpl_toolkits.mplot3d import Axes3D  # noqa: F401


def create_faceplate(n_theta=160, n_z=160):
    """Tạo bề mặt mặt nạ kim loại của Doctor Doom trong tọa độ 3D."""
    theta = np.linspace(-0.46 * np.pi, 0.46 * np.pi, n_theta)
    z = np.linspace(-1.25, 1.15, n_z)
    TH, Z = np.meshgrid(theta, z)

    # Độ rộng cơ bản theo chiều cao (hẹp dần ở cằm, rộng ở gò má & trán)
    jaw_taper = np.where(Z < -0.2, 1.0 - 0.38 * (np.maximum(-0.2 - Z, 0.0) / 1.05) ** 1.35, 1.0)
    forehead_taper = np.where(Z > 0.55, 1.0 - 0.22 * (np.maximum(Z - 0.55, 0.0) / 0.60) ** 1.6, 1.0)
    rx = 0.88 * jaw_taper * forehead_taper

    # Độ sâu (chiều trước-sau)
    ry = 0.82 * np.where(Z > 0.5, 1.0 - 0.25 * (np.maximum(Z - 0.5, 0.0) / 0.65) ** 1.5, 1.0)
    ry = ry * np.where(Z < -0.4, 1.0 - 0.18 * (np.maximum(-0.4 - Z, 0.0) / 0.85) ** 1.2, 1.0)

    X = rx * np.sin(TH)
    Y = ry * np.cos(TH)

    # Làm vuông phần cằm đặc trưng
    chin_mask = np.exp(-((Z + 1.08) / 0.22) ** 2) * np.exp(-(X / 0.35) ** 2)
    Y += 0.08 * chin_mask

    # Gờ lông mày cau có (brow ridge) tạo vẻ uy nghiêm, dữ tợn
    brow_z = 0.30 + 0.26 * (np.abs(X) ** 1.25)
    brow_ridge = np.exp(-((Z - brow_z) / 0.085) ** 2) * np.exp(-(X / 0.62) ** 4)
    Y += 0.11 * brow_ridge

    # Sống mũi kim loại sắc cạnh
    nose_mask = (
        np.exp(-(X / 0.095) ** 2)
        * (1.0 / (1.0 + np.exp(-(Z + 0.18) * 18.0)))
        * (1.0 / (1.0 + np.exp((Z - 0.36) * 14.0)))
    )
    nose_tip = np.exp(-((Z + 0.10) / 0.10) ** 2) * np.exp(-(X / 0.11) ** 2)
    Y += 0.15 * nose_mask + 0.08 * nose_tip

    # Gò má góc cạnh
    cheek_ridge = (
        np.exp(-((np.abs(X) - 0.48) / 0.18) ** 2)
        * np.exp(-((Z - 0.02) / 0.16) ** 2)
    )
    Y += 0.07 * cheek_ridge

    # Đường rãnh má (cheekbone crease) kéo xuống hàm
    cheek_crease = (
        np.exp(-((np.abs(X) - (0.36 - 0.08 * Z)) / 0.035) ** 2)
        * np.where((Z > -0.85) & (Z < 0.05), 1.0, 0.0)
    )
    Y -= 0.035 * cheek_crease

    # Hốc mắt sâu hình thang nghiêng dưới gờ mày
    eye_center_z = 0.19 + 0.14 * (np.abs(X) - 0.20)
    eye_mask = (
        (np.abs(X) > 0.14)
        & (np.abs(X) < 0.50)
        & (Z > eye_center_z - 0.075)
        & (Z < eye_center_z + 0.065)
    )
    # Làm mượt mép hốc mắt
    eye_depth = (
        np.exp(-((np.abs(X) - 0.32) / 0.15) ** 4)
        * np.exp(-((Z - eye_center_z) / 0.065) ** 4)
    )
    Y -= 0.18 * eye_depth

    # Khung miệng hình chữ nhật / thang và các khe thở dọc
    mouth_box = (
        np.exp(-(X / 0.34) ** 6)
        * np.exp(-((Z + 0.56) / 0.20) ** 6)
    )
    Y -= 0.08 * mouth_box

    # Các khe dọc (breather slits) trên phần miệng
    slit_wave = np.cos(2.0 * np.pi * X / 0.095)
    slits = np.where((np.abs(X) < 0.30) & (Z > -0.71) & (Z < -0.41), np.clip(slit_wave, -1, 1), 0.0)
    Y -= 0.035 * slits

    # Tạo màu sắc kim loại (bạc/thép) & tối dần ở hốc mắt, khe miệng
    colors = np.ones((n_z, n_theta, 3))
    base_steel = np.array([0.74, 0.77, 0.81])
    colors *= base_steel

    # Làm tối hốc mắt
    colors[eye_mask] = np.array([0.04, 0.05, 0.07])

    # Đôi mắt phát sáng bên trong hốc mắt
    glow_dist = ((np.abs(X) - 0.30) / 0.075) ** 2 + ((Z - (eye_center_z - 0.005)) / 0.028) ** 2
    eye_glow = eye_mask & (glow_dist < 1.0)
    colors[eye_glow] = np.array([0.78, 0.95, 1.0])

    # Làm tối các khe thở ở miệng
    slit_dark = (np.abs(X) < 0.30) & (Z > -0.71) & (Z < -0.41) & (slit_wave > 0.25)
    colors[slit_dark] = np.array([0.12, 0.13, 0.15])

    return X, Y, Z, colors


def create_hood(n_theta=140, n_z=120):
    """Tạo mũ trùm đầu (hood) màu xanh lục sẫm đặc trưng bao quanh mặt nạ."""
    # Bao phủ từ phía sau vòng ra hai bên mặt
    theta = np.linspace(0.42 * np.pi, 1.58 * np.pi, n_theta)
    z = np.linspace(-1.35, 1.48, n_z)
    TH, Z = np.meshgrid(theta, z)

    # Mở rộng bán kính để mũ trùm phủ ngoài mặt nạ
    top_peak = np.exp(-((Z - 1.32) / 0.25) ** 2) * 0.12 * np.cos(TH - np.pi)
    r_hood = 1.06 + 0.10 * np.exp(-((Z - 0.15) / 0.85) ** 2) + top_peak

    # Vải rủ nhẹ tạo nếp gấp
    folds = 0.035 * np.sin(7.0 * TH + 2.5 * Z) + 0.02 * np.cos(11.0 * TH - 1.5 * Z)
    R = r_hood + folds

    # Nhọn nhẹ ở đỉnh trùm
    peak_z = Z + 0.16 * np.exp(-((TH - np.pi) / 0.7) ** 2) * np.exp(-((Z - 1.2) / 0.4) ** 2)

    X = R * np.sin(TH)
    Y = R * np.cos(TH) * 0.98 - 0.06

    # Thu hẹp nhẹ phần đỉnh mũ
    dome = np.where(Z > 0.95, 1.0 - 0.65 * (np.maximum(Z - 0.95, 0.0) / 0.55) ** 1.7, 1.0)
    X *= np.clip(dome, 0.15, 1.0)
    Y = Y * np.clip(dome, 0.25, 1.0) - 0.12 * (1.0 - np.clip(dome, 0.25, 1.0))

    colors = np.ones((n_z, n_theta, 3)) * np.array([0.08, 0.28, 0.13])
    return X, Y, peak_z, colors


def get_rivets():
    """Tạo các đinh tán kim loại dọc theo viền mặt nạ và gò má."""
    rivet_coords = []
    # Hai bên thái dương & má
    for sign in (-1, 1):
        for z_val, th_val in [
            (0.65, 0.36 * np.pi),
            (0.35, 0.40 * np.pi),
            (-0.05, 0.41 * np.pi),
            (-0.45, 0.39 * np.pi),
            (-0.82, 0.34 * np.pi),
        ]:
            jaw_taper = 1.0 - 0.38 * ((-0.2 - z_val) / 1.05) ** 1.35 if z_val < -0.2 else 1.0
            forehead_taper = 1.0 - 0.22 * ((z_val - 0.55) / 0.60) ** 1.6 if z_val > 0.55 else 1.0
            rx = 0.88 * jaw_taper * forehead_taper
            ry = 0.82 * (1.0 - 0.25 * ((z_val - 0.5) / 0.65) ** 1.5 if z_val > 0.5 else 1.0)
            ry *= 1.0 - 0.18 * ((-0.4 - z_val) / 0.85) ** 1.2 if z_val < -0.4 else 1.0
            x = sign * rx * np.sin(th_val)
            y = ry * np.cos(th_val) + 0.015
            rivet_coords.append((x, y, z_val))
    return np.array(rivet_coords)


def render_dr_doom_mask(save_path=None, show=True):
    fig = plt.figure(figsize=(9, 9), facecolor="#0b0e14")
    ax = fig.add_subplot(111, projection="3d", facecolor="#0b0e14")

    ls = LightSource(azdeg=315, altdeg=38)

    # 1. Vẽ mũ trùm xanh lục sẫm
    hx, hy, hz, h_colors = create_hood()
    h_shaded = ls.shade_rgb(h_colors, hz, vert_exag=0.9, blend_mode="soft")
    ax.plot_surface(
        hx, hy, hz,
        facecolors=h_shaded,
        rstride=1, cstride=1,
        linewidth=0, edgecolor="none", antialiased=True, shade=False,
    )

    # 2. Vẽ mặt nạ kim loại
    fx, fy, fz, f_colors = create_faceplate()
    f_shaded = ls.shade_rgb(f_colors, fy, vert_exag=2.4, blend_mode="soft")
    ax.plot_surface(
        fx, fy, fz,
        facecolors=f_shaded,
        rstride=1, cstride=1,
        linewidth=0, edgecolor="none", antialiased=True, shade=False,
    )

    # 3. Vẽ các đinh tán kim loại
    rivets = get_rivets()
    ax.scatter(
        rivets[:, 0], rivets[:, 1], rivets[:, 2],
        color="#d8e0ea", s=55, edgecolors="#1e293b", linewidths=0.9, depthshade=True,
    )

    # Cấu hình góc nhìn & trục
    ax.view_init(elev=10, azim=82)
    ax.set_xlim(-1.25, 1.25)
    ax.set_ylim(-1.25, 1.25)
    ax.set_zlim(-1.35, 1.45)
    ax.set_box_aspect([1.0, 1.0, 1.12])
    ax.set_axis_off()

    fig.suptitle(
        "DOCTOR DOOM — 3D MASK (NumPy & Matplotlib)",
        color="#e2e8f0", fontsize=14, fontweight="bold", y=0.95,
    )

    plt.tight_layout()
    if save_path:
        plt.savefig(save_path, dpi=180, facecolor=fig.get_facecolor(), bbox_inches="tight")
    if show:
        plt.show()
    plt.close(fig)


if __name__ == "__main__":
    render_dr_doom_mask(show=True)
