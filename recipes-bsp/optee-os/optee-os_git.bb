DESCRIPTION = "OP-TEE OS for R-Car Gen4"

LICENSE = "BSD-2-Clause & BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=c1f21c4f72f372ef38a5a4aee55ec173"

COMPATIBLE_MACHINE = "sparrow-hawk"
PACKAGE_ARCH = "${MACHINE_ARCH}"

inherit deploy python3native

PV = "4.3.0+renesas+git${SRCPV}"

BRANCH = "rcar-gen4_4.3.0_s4+v4x"
SRCREV = "88d065bcc928dd331b6d25e0c9a9c08c23d3d029"

SRC_URI = " \
    git://github.com/renesas-rcar/optee_os.git;branch=${BRANCH};protocol=https \
    file://0001-plat-rcar_gen4-Move-TZDRAM-to-0x44400000.patch \
"
FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

S = "${WORKDIR}/git"

DEPENDS = "python3-cryptography-native python3-pyelftools-native"

export CROSS_COMPILE64 = "${TARGET_PREFIX}"
export CRYPTOGRAPHY_OPENSSL_NO_LEGACY = "1"

# Let the Makefile handle setting up the flags as it is a standalone application
LDFLAGS[unexport] = "1"
libdir[unexport] = "1"

EXTRA_OEMAKE = "-e MAKEFLAGS="

# Keep in sync with the address of the BL32 entry point in ATF
OPTEE_TZDRAM_START ?= "0x44400000"
OPTEE_TZDRAM_SIZE ?= "0x02000000"

# Extra make options, e.g. "CFG_TEE_CORE_LOG_LEVEL=3" for debugging
OPTEE_EXTRA_OPTS ?= ""

do_compile() {
    oe_runmake PLATFORM=rcar_gen4 LSI=V4H CFG_ARM64_core=y \
        CFG_TZDRAM_START=${OPTEE_TZDRAM_START} \
        CFG_TZDRAM_SIZE=${OPTEE_TZDRAM_SIZE} \
        ${OPTEE_EXTRA_OPTS}
}

do_install() {
    install -d ${D}${includedir}/optee/export-user_ta
    cp -a ${S}/out/arm-plat-rcar_gen4/export-ta_arm64/. ${D}${includedir}/optee/export-user_ta/
}
FILES:${PN}-dev = "${includedir}/optee"
INSANE_SKIP:${PN}-dev += "staticdev arch ldflags"
ALLOW_EMPTY:${PN} = "1"

do_deploy() {
    install -d ${DEPLOYDIR}
    install -m 0644 ${S}/out/arm-plat-rcar_gen4/core/tee.elf ${DEPLOYDIR}/tee-${MACHINE}.elf
    install -m 0644 ${S}/out/arm-plat-rcar_gen4/core/tee-raw.bin ${DEPLOYDIR}/tee-${MACHINE}.bin
}
addtask deploy before do_build after do_compile
