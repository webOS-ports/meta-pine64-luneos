# to debug some issues
# EXTRA_OEMESON:append:pinephone = " --buildtype=debug "

# enable both lima and panfrost to be able to reuse mesa sstate between pp and ppp
# meta-rockchip is enabling panfrost for rk3399:
# mesa_%.bbappend:PACKAGECONFIG:append:rk3399 = " kmsro panfrost"
PACKAGECONFIG:append = " panfrost lima libclc"

# mesa-native has to build the CLC compiler itself (libclc sets -Dmesa-clc=enabled
# there), and mesa refuses that with "Feature llvm cannot be disabled: CLC requires
# LLVM" unless -Dllvm=enabled, which only PACKAGECONFIG[gallium-llvm] sets.
# meta-luneui adds gallium-llvm for qemu machines only, so mesa-native fails
# do_configure for every other machine without this.
#
# Keep it class-native: the target build uses -Dmesa-clc=system and just consumes
# the mesa-clc that mesa-native installs, so it does not need llvm itself. Adding
# gallium-llvm unconditionally instead would make libgallium depend on llvm at
# runtime and pull LLVM into every device image, which is not what we shipped on
# scarthgap.
PACKAGECONFIG:append:class-native = " gallium-llvm"

# pinephone, pinephonepro and pinetab2 share their target packages (DEFAULTTUNE
# "aarch64"), webruntime included, but only while mesa's task hashes agree.
# meta-rockchip appends "panfrost libclc" (from MALI_DRIVER) a second time on the
# two Rockchip machines, so PACKAGECONFIG read differently on each - same drivers,
# different hash - and the difference reached webruntime through gstreamer: each
# machine compiled webruntime itself (luneos-ci jobs 18519272787, 18532230205,
# 18532230206). Sorted and without duplicates it is one value for all three.
python () {
    if d.getVar('MACHINE') in ('pinephone', 'pinephonepro', 'pinetab2'):
        d.setVar('PACKAGECONFIG', ' '.join(sorted(set((d.getVar('PACKAGECONFIG') or '').split()))))
}
