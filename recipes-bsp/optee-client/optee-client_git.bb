DESCRIPTION = "OP-TEE client library and tee-supplicant"
HOMEPAGE = "https://github.com/OP-TEE/optee_client"

LICENSE = "BSD-2-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=69663ab153298557a59c67a60a743e5b"

PV = "4.3.0+git${SRCPV}"
SRCREV = "a5b1ffcd26e328af0bbf18ab448a38ecd558e05c"
SRC_URI = " \
    git://github.com/OP-TEE/optee_client.git;branch=master;protocol=https \
    file://tee-supplicant.service \
"

S = "${WORKDIR}/git"

inherit cmake pkgconfig systemd

DEPENDS = "util-linux"

EXTRA_OECMAKE = " \
    -DCFG_WERROR=OFF \
    -DCFG_TEE_FS_PARENT_PATH=/var/lib/tee \
    -DCFG_TEE_CLIENT_LOAD_PATH=/lib \
"

do_install:append() {
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/tee-supplicant.service ${D}${systemd_system_unitdir}/
}

SYSTEMD_SERVICE:${PN} = "tee-supplicant.service"
SYSTEMD_AUTO_ENABLE = "enable"
