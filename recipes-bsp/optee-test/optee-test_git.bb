DESCRIPTION = "OP-TEE sanity testsuite (xtest)"
HOMEPAGE = "https://github.com/OP-TEE/optee_test"

LICENSE = "BSD-2-Clause & GPL-2.0-only"
LIC_FILES_CHKSUM = "file://LICENSE.md;md5=a8fa504109e4cd7ea575bc49ea4be560"

PV = "4.3.0+git${SRCPV}"
SRCREV = "9d4c4fb9638fb533211037016b6da12fbbcc4bb6"
SRC_URI = "git://github.com/OP-TEE/optee_test.git;branch=master;protocol=https"

S = "${WORKDIR}/git"

inherit python3native

DEPENDS = "optee-os optee-client openssl python3-cryptography-native python3-pyelftools-native"

# Do not use the flags of Yocto for the TAs. The dev kit has its own
LDFLAGS[unexport] = "1"

export CRYPTOGRAPHY_OPENSSL_NO_LEGACY = "1"

EXTRA_OEMAKE = " \
    TA_DEV_KIT_DIR=${STAGING_INCDIR}/optee/export-user_ta \
    OPTEE_CLIENT_EXPORT=${STAGING_DIR_HOST}${prefix} \
    CROSS_COMPILE_HOST=${TARGET_PREFIX} \
    CROSS_COMPILE_TA=${TARGET_PREFIX} \
    CROSS_COMPILE=${TARGET_PREFIX} \
    COMPILE_NS_USER=64 \
    O=${B}/out \
"

B = "${S}"

do_compile() {
    oe_runmake xtest ta test_plugin
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${B}/out/xtest/xtest ${D}${bindir}/
    install -d ${D}${nonarch_base_libdir}/optee_armtz
    find ${B}/out/ta -name '*.ta' -exec install -m 0444 {} ${D}${nonarch_base_libdir}/optee_armtz/ \;
    # Plugin for the test of the plugin framework of tee-supplicant
    install -d ${D}${libdir}/tee-supplicant/plugins
    install -m 0644 ${B}/out/supp_plugin/*.plugin ${D}${libdir}/tee-supplicant/plugins/
}

FILES:${PN} += "${nonarch_base_libdir}/optee_armtz ${libdir}/tee-supplicant"
INSANE_SKIP:${PN} += "ldflags already-stripped"
