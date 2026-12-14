SUMMARY = "Quectel EG25 management daemon"

LICENSE = "GPL-3.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=d32239bcb673463ab874e80d47fae504"

DEPENDS = "glib-2.0 libgpiod libgudev libusb glib-2.0-native curl"
RDEPENDS:${PN} = "atinout"

inherit meson systemd pkgconfig

PV = "0.5.2+git"
PR = "r2"

SRCREV = "2d8a19bfd7a4575489f1cb5adab042ad49ffec88"
SRC_URI = " \
    git://gitlab.com/mobian1/devices/eg25-manager.git;protocol=https;branch=master \
    file://0001-Fix-udev-dir-for-LuneOS.patch \
    file://0003-toml-let-expand-make-the-first-allocation.patch \
    file://0004-gnss-keep-the-assistance-data-descriptor-open-for-th.patch \
    file://0005-at-with-oFono-only-count-the-modem-configured-after-.patch \
    file://eg25-manager.service \
    file://eg25-mbn-select \
    file://eg25-mbn-select.service \
    file://eg25-mbn.conf \
"

# VoLTE: the carrier configuration (MBN) is chosen by eg25-mbn-select from the
# SIM's network, see that script. It replaces 0002-Add-VoLTE-configuration.patch,
# which sent "AutoSel",1 at every start and so put networks the modem has no
# profile for (Odido among them) back on ROW_Generic_3GPP, where VoLTE does
# not come up.
SYSTEMD_SERVICE:${PN} = "eg25-manager.service eg25-mbn-select.service"

do_install:append() {
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/eg25-manager.service ${D}${systemd_system_unitdir}/eg25-manager.service
    install -m 0644 ${UNPACKDIR}/eg25-mbn-select.service ${D}${systemd_system_unitdir}/eg25-mbn-select.service
    install -d ${D}${sbindir} ${D}${sysconfdir}
    install -m 0755 ${UNPACKDIR}/eg25-mbn-select ${D}${sbindir}/eg25-mbn-select
    install -m 0644 ${UNPACKDIR}/eg25-mbn.conf ${D}${sysconfdir}/eg25-mbn.conf
}

FILES:${PN} = "/usr/udev \
               /usr/udev/rules.d \
               /usr/udev/rules.d/80-modem-eg25.rules \
               ${libdir} \
               ${datadir}/eg25-manager \
               ${bindir}/eg25-manager \
               ${systemd_system_unitdir}/eg25-manager.service \
               ${systemd_system_unitdir}/eg25-mbn-select.service \
               ${sbindir}/eg25-mbn-select \
               ${sysconfdir}/eg25-mbn.conf \
"
CONFFILES:${PN} = "${sysconfdir}/eg25-mbn.conf"
