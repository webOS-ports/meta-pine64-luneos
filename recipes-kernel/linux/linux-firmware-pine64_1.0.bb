DESCRIPTION = "Various firmware files for Pine64 PinePhone, PinePhonePro and PineTab2"
LICENSE = "Proprietary"
LIC_FILES_CHKSUM = "file://${UNPACKDIR}/LICENCE.rtlwifi_firmware.txt;md5=00d06cfd3eddd5a2698948ead2ad54a5"

COMPATIBLE_MACHINE = "pinephonepro|pinephone|pinetab2"
# What it installs differs per machine (the do_install appends and pinephonepro's
# BCM4345C5.hcd below), so it is a package per machine, not one for the tune
# the three machines share.
PACKAGE_ARCH = "${MACHINE_ARCH}"

# wireless-regdb splits into two mutually-conflicting packages:
#
#   wireless-regdb          -> /usr/lib/crda/regulatory.bin   (legacy CRDA)
#   wireless-regdb-static   -> /lib/firmware/regulatory.db{,.p7s}
#
# Only the -static one is loadable by the kernel. Depending on the plain
# package left the device with no regdb at all, so cfg80211 fell back to the
# built-in "world" domain, which is NO-IR on 5GHz and 2.4GHz ch12-14:
#
#   faux_driver regulatory: Direct firmware load for regulatory.db failed, -2
#   brcmfmac: brcmf_set_channel: set chanspec 0xd022 fail, reason -52
#
# The card then associates (the fullmac firmware still hears beacons) but
# cannot transmit EAPOL, so the WPA handshake dies and the UI sits forever on
# "Connecting":
#
#   wlan0: Associated with cc:28:aa:a1:45:84
#   wlan0: Authentication with cc:28:aa:a1:45:84 timed out.
#
# The kernel is built with CONFIG_CFG80211_REQUIRE_SIGNED_REGDB=y, so the
# .p7s signature that ships alongside the .db is required too - another
# reason the CRDA package cannot substitute.
RDEPENDS:${PN} = "wireless-regdb-static"

SRCREV_kernel = "e6b9001e91110c654573b8f8e2db6155d10d3b57"
SRCREV_ap6256bt = "a30bf312b268eab42d38fab0cc3ed3177895ff5d"
SRCREV_wifinonfree = "f713a6054746bc61ece1c8696dce91a7b7e22dd9"
SRCREV_bes2600 = "7a305de61771a84f1264866b204cf172df6d9195"
SRCREV_ov5640cam = "61beaa4eb1ad87ad067cfbe123fbcd0a0cf01246"
# megous.com went unreachable (wget exits 4 on every attempt), which took the whole recipe
# down with it. maemo-leste republishes the identical blobs on GitHub -- both files are
# byte-for-byte the same as the megous ones, verified against the sha256sums below -- so
# this is a host swap, not a firmware change. Pinned to a commit rather than a branch so
# the URL keeps meaning the same bytes.
SRCREV_rtl8723bt = "d90fa8a98cec71011c87c847f23a38ee75f85f20"

# rtw88 firmware for the RTL8723CS (the wifi half is an RTL8703B). The kernel here
# is built with CONFIG_RTW88_8723CS=m (see linux-pinephone/extra.cfg), and rtw88
# loads rtw88/rtw8703b_fw.bin - a different file in a different directory from the
# rtlwifi/rtl8723bs_*.bin the old staging driver used. Without it the modules probe
# and then fail the firmware request, so there is no wlan0 at all.
# SRCREV_kernel above predates these blobs, hence a separate revision; both files
# are byte-identical at this commit and at linux-firmware HEAD.
SRCREV_rtw8703b = "a030a6d4cabb5f7f72e3670c219c9364aa400431"

SRCREV_FORMAT = "wifinonfree_bes2600_ov5640cam"

# gitlab.manjaro.org resolves IPv6-only and is currently unreachable from here
# (do_fetch failed for every machine), so nothing that all machines need may live
# there any more. rockchip/dptx.bin is now taken from linux-firmware upstream, which
# carries the same firmware at the SRCREV_kernel already pinned above; it was not
# byte-compared against the Manjaro copy, which is unreachable. The only remaining
# Manjaro fetch, BCM4345C5.hcd, is now vendored in-layer - see the bottom of this
# recipe. Nothing here reaches gitlab.manjaro.org any more.
SRC_URI = " \
    https://git.kernel.org/pub/scm/linux/kernel/git/firmware/linux-firmware.git/plain/rtlwifi/rtl8723bs_ap_wowlan.bin?id=${SRCREV_kernel};downloadfilename=rtl8723bs_ap_wowlan.bin;name=rtl8723bs_ap_wowlan \
    https://git.kernel.org/pub/scm/linux/kernel/git/firmware/linux-firmware.git/plain/rtlwifi/rtl8723bs_wowlan.bin?id=${SRCREV_kernel};downloadfilename=rtl8723bs_wowlan.bin;name=rtl8723bs_wowlan \
    https://git.kernel.org/pub/scm/linux/kernel/git/firmware/linux-firmware.git/plain/rtlwifi/rtl8723bs_nic.bin?id=${SRCREV_kernel};downloadfilename=rtl8723bs_nic.bin;name=rtl8723bs_nic \
    https://git.kernel.org/pub/scm/linux/kernel/git/firmware/linux-firmware.git/plain/rtlwifi/rtl8723bs_bt.bin?id=${SRCREV_kernel};downloadfilename=rtl8723bs_bt.bin;name=rtl8723bs_bt \
    https://git.kernel.org/pub/scm/linux/kernel/git/firmware/linux-firmware.git/plain/mediatek/mt7610u.bin?id=${SRCREV_kernel};downloadfilename=mt7610u.bin;name=mt7610u \
    https://git.kernel.org/pub/scm/linux/kernel/git/firmware/linux-firmware.git/plain/rockchip/dptx.bin?id=${SRCREV_kernel};downloadfilename=dptx.bin;name=dptx \
    https://raw.githubusercontent.com/maemo-leste/linux-firmware-pine64-rtl8723-bt/${SRCREV_rtl8723bt}/rtl_bt/rtl8723cs_xx_fw.bin;downloadfilename=rtl8723cs_xx_fw.bin;name=rtl8723cs_xx_fw \
    https://raw.githubusercontent.com/maemo-leste/linux-firmware-pine64-rtl8723-bt/${SRCREV_rtl8723bt}/rtl_bt/rtl8723cs_xx_config.bin;downloadfilename=rtl8723cs_xx_config.bin;name=rtl8723cs_xx_config \
    https://git.kernel.org/pub/scm/linux/kernel/git/firmware/linux-firmware.git/plain/rtw88/rtw8703b_fw.bin?id=${SRCREV_rtw8703b};downloadfilename=rtw8703b_fw.bin;name=rtw8703b_fw \
    https://git.kernel.org/pub/scm/linux/kernel/git/firmware/linux-firmware.git/plain/rtw88/rtw8703b_wow_fw.bin?id=${SRCREV_rtw8703b};downloadfilename=rtw8703b_wow_fw.bin;name=rtw8703b_wow_fw \
    https://git.kernel.org/pub/scm/linux/kernel/git/firmware/linux-firmware.git/plain/LICENCE.rtlwifi_firmware.txt?id=${SRCREV_kernel};downloadfilename=LICENCE.rtlwifi_firmware.txt;name=LICENSE_rtlwifi \
    https://git.kernel.org/pub/scm/linux/kernel/git/firmware/linux-firmware.git/plain/LICENCE.mediatek?id=${SRCREV_kernel};downloadfilename=LICENCE.mediatek;name=LICENSE_mediatek \
    git://gitlab.com/pine64-org/bes2600-firmware.git;branch=main;protocol=https;name=bes2600;destsuffix=${BB_GIT_DEFAULT_DESTSUFFIX}/bes2600 \
    git://github.com/RPi-Distro/firmware-nonfree.git;branch=buster;protocol=https;name=wifinonfree;destsuffix=${BB_GIT_DEFAULT_DESTSUFFIX}/wifinonfree \
    git://github.com/pmsourcedump/ov5640.git;branch=master;protocol=https;name=ov5640cam;destsuffix=${BB_GIT_DEFAULT_DESTSUFFIX}/ov5640cam \
"

SRC_URI[rtl8723bs_ap_wowlan.sha256sum] = "957707c7d6e01564685a801da1084a60b6b726c3d756d54dbe56ce064110e288"
SRC_URI[rtl8723bs_wowlan.sha256sum] = "534f6c4ad8a8068f7888db7af83408f0d2ef04e5d4fc8514e07522a4b0bab3a7"
SRC_URI[rtl8723bs_nic.sha256sum] = "a52b5a7be4841b4b2839eddf5122b3300a3610866abe4bb3c3c9e444c8ab7969"
SRC_URI[rtl8723bs_bt.sha256sum] = "774f6628ae2cd7d6d8563cbf88f67f9a95e895cb44b55fb26ffdf895fdf26aea"
SRC_URI[rtl8723cs_xx_fw.sha256sum] = "c68091565d90c29735bedf72d0bf6590c186ab802ef4fef4caa66ef5af25b870"
SRC_URI[rtl8723cs_xx_config.sha256sum] = "492531d5a0a44ed5d0e174476543735eafe2cacc5ff5ce9e8e10092d303b563c"
SRC_URI[rtw8703b_fw.sha256sum] = "5e32bd891c74a0719c871726b74490cf5e1a05cdcefb8fe2414f80fffdeb9f9d"
SRC_URI[rtw8703b_wow_fw.sha256sum] = "7156b0d2b4580e63d11a3a78258c35ff28e840c7c6428953920ae6a1cd5d05ac"
SRC_URI[ov5640_af.sha256sum] = "439245623bc99f3b0d8c44d47baed3cc17cad01b9191509c89bb8d92a98949c9"
SRC_URI[mt7610u.sha256sum] = "5a4268e9021bb587426ba624b425f1e660bfc82cd63b36ad3ce6fb9ce6751760"
SRC_URI[dptx.sha256sum] = "203c5f061fb5075e4ca5398f8becc74e7cc450b494af857da5400788a7eae20b"
SRC_URI[LICENSE_rtlwifi.sha256sum] = "a61351665b4f264f6c631364f85b907d8f8f41f8b369533ef4021765f9f3b62e"
SRC_URI[LICENSE_mediatek.sha256sum] = "a90d3f66704d85889945fec5525ea77622549da83aced1aac99828383f8f1805"

do_configure() {
}

do_compile() {
}

do_install() {
    install -d ${D}${nonarch_base_libdir}/firmware/rtlwifi/
    install -m 0644 ${UNPACKDIR}/rtl8723bs_nic.bin ${D}${nonarch_base_libdir}/firmware/rtlwifi/rtl8723bs_nic.bin
    install -m 0644 ${UNPACKDIR}/rtl8723bs_bt.bin ${D}${nonarch_base_libdir}/firmware/rtlwifi/rtl8723bs_bt.bin
    install -m 0644 ${UNPACKDIR}/rtl8723bs_wowlan.bin ${D}${nonarch_base_libdir}/firmware/rtlwifi/rtl8723bs_wowlan.bin
    install -d ${D}${nonarch_base_libdir}/firmware/rtl_bt/
    install -m 0644 ${UNPACKDIR}/rtl8723cs_xx_fw.bin ${D}${nonarch_base_libdir}/firmware/rtl_bt/rtl8723cs_xx_fw.bin
    install -m 0644 ${UNPACKDIR}/rtl8723cs_xx_config.bin ${D}${nonarch_base_libdir}/firmware/rtl_bt/rtl8723cs_xx_config.bin
    install -m 0644 ${S}/ov5640cam/ov5640_af.bin ${D}${nonarch_base_libdir}/firmware/ov5640_af.bin
}

do_install:append:pinephone() {
    install -d ${D}${nonarch_base_libdir}/firmware/rtw88/
    install -m 0644 ${UNPACKDIR}/rtw8703b_fw.bin ${D}${nonarch_base_libdir}/firmware/rtw88/rtw8703b_fw.bin
    install -m 0644 ${UNPACKDIR}/rtw8703b_wow_fw.bin ${D}${nonarch_base_libdir}/firmware/rtw88/rtw8703b_wow_fw.bin
}

do_install:append:pinephonepro() {
    install -d ${D}${nonarch_base_libdir}/firmware/rockchip/
    install -d ${D}${nonarch_base_libdir}/firmware/brcm/
    install -m 0644 ${UNPACKDIR}/dptx.bin ${D}${nonarch_base_libdir}/firmware/rockchip/dptx.bin
    install -m 0644 ${UNPACKDIR}/BCM4345C5.hcd ${D}${nonarch_base_libdir}/firmware/brcm
    install -m 0644 ${S}/wifinonfree/brcm/brcmfmac4345* ${D}${nonarch_base_libdir}/firmware/brcm
    ln -s brcmfmac43456-sdio.txt ${D}${nonarch_base_libdir}/firmware/brcm/brcmfmac43456-sdio.pine64,pinephone-pro.txt
}

do_install:append:pinetab2() {
    install -d ${D}${nonarch_base_libdir}/firmware/rockchip/
    install -m 0644 ${UNPACKDIR}/dptx.bin ${D}${nonarch_base_libdir}/firmware/rockchip/dptx.bin
    install -d ${D}${nonarch_base_libdir}/firmware/bes2600/
    install -m 0644 ${S}/bes2600/firmware/bes2600/bes2600_factory.txt ${D}${nonarch_base_libdir}/firmware/bes2600/bes2600_factory.txt
    # The BES2600 driver builds with STANDARD_FACTORY_EFUSE_FLAG=y by default, so
    # its sscanf format expects 31 fields ending in
    #     ##select_efuse_flag\nselect_efuse:%hx\n%%
    # The file pine64 ships stops after the ##bt section and has only 30, so the
    # parse fails and the probe never gets past "factory cali data get failed":
    #     bes2600_factory.txt parse fail
    # Append the missing section. 0 is the value the driver itself uses when the
    # field is absent or the flag is compiled out (bes2600_factory.c:250, :538),
    # so this changes no calibration behaviour - it only makes the file parseable.
    if ! grep -q "select_efuse" ${D}${nonarch_base_libdir}/firmware/bes2600/bes2600_factory.txt; then
        sed -i 's|^%%$|##select_efuse_flag\nselect_efuse:0x0\n%%|' \
            ${D}${nonarch_base_libdir}/firmware/bes2600/bes2600_factory.txt
    fi
    install -m 0644 ${S}/bes2600/firmware/bes2600/best2002_fw_boot_sdio.bin ${D}${nonarch_base_libdir}/firmware/bes2600/best2002_fw_boot_sdio.bin
    install -m 0644 ${S}/bes2600/firmware/bes2600/best2002_fw_sdio.bin ${D}${nonarch_base_libdir}/firmware/bes2600/best2002_fw_sdio.bin
    install -m 0644 ${S}/bes2600/firmware/bes2600/best2002_fw_sdio_btrf.bin ${D}${nonarch_base_libdir}/firmware/bes2600/best2002_fw_sdio_btrf.bin
    install -m 0644 ${S}/bes2600/firmware/bes2600/best2002_fw_sdio_nosignal.bin ${D}${nonarch_base_libdir}/firmware/bes2600/best2002_fw_sdio_nosignal.bin
    install -d ${D}${nonarch_base_libdir}/firmware/mediatek/
    install -m 0644 ${UNPACKDIR}/mt7610u.bin ${D}${nonarch_base_libdir}/firmware/mediatek/mt7610u.bin
}

FILES:${PN} = "${nonarch_base_libdir}/firmware"

# PinePhone Pro Bluetooth firmware, shipped in-layer.
#
# It used to come from gitlab.manjaro.org, which now resolves IPv6-only and is
# unreachable, and it has no upstream linux-firmware equivalent. This copy is the
# one bundled with the okpine PinePhone Pro kernel tree and identifies itself as:
#
#     BCM4345C5 Ampak_CL1.5 UART 37.4 MHz BT 5.0 [Baseline: 0021]
#
# armbian/firmware carries a different build of the same firmware (Ampak_CL1,
# Version 0039.0089) with the same 37.4 MHz crystal. CL1 vs CL1.5 is an Ampak
# module hardware revision, so the CL1.5 file is the one matching this board; if
# BT ever misbehaves, that armbian build is the first thing to try.
#
# Vendored rather than fetched: this layer already ships binary firmware this way
# for u-boot (rk3568_bl31_*.elf, rk3566_ddr_*.bin), and it removes the last
# dependency on a host that has already gone down once.
SRC_URI:append:pinephonepro = " file://BCM4345C5.hcd"
