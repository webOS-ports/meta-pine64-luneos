# As in mesa.bbappend: meta-rockchip appends "v4l2codecs" a second time on
# pinephonepro (ENABLE_STATELESS_VPU_GST), which meta-luneos already enables, so
# PACKAGECONFIG read differently there than on pinephone and pinetab2 and kept
# webruntime from being shared between them. Sorted and without duplicates it is
# one value for every machine on the aarch64 package arch, tissot included.
python () {
    if d.getVar('TUNE_PKGARCH') == 'aarch64':
        d.setVar('PACKAGECONFIG', ' '.join(sorted(set((d.getVar('PACKAGECONFIG') or '').split()))))
}
