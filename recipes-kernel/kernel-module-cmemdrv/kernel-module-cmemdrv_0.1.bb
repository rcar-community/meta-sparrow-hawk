SUMMARY = "Cache Memory Primitive Module"
DESCRIPTION = "cmem driver"
LICENSE = "GPL-2.0-only & MIT"
LIC_FILES_CHKSUM = " \
    file://${S}/GPL-COPYING;md5=b234ee4d69f5fce4486a80fdaf4a4263 \
    file://${S}/MIT-COPYING;md5=fea016ce2bdf2ec10080f69e9381d378 \
"

require include/rcar-bsp-modules-common.inc

inherit module

COMPATIBLE_MACHINE = "(rcar-gen3|rcar-gen4)"
DEPENDS = "linux-renesas"

PN = "kernel-module-cmemdrv"
DEPENDS = "linux-renesas"
KERNEL_MODULE_PACKAGE_SUFFIX = ""

RENESAS_CMEM_URL ?= "git://github.com/renesas-rcar/cmem.git;protocol=https"
SRC_URI = "${RENESAS_CMEM_URL};nobranch=1"

SRCREV:sparrow-hawk = "cbff149453ab1bb3597560cbfa3cec005bae0735"

S = "${WORKDIR}/git"

FILES:${PN}:append = " \
    ${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra/cmem.ko \
    /usr/include \
"

PACKAGES = " \
    ${PN} \
    ${PN}-dev \
    ${PN}-dbg \
"

do_install:append () {
    install -d ${D}${includedir}/linux
    install -m 644 ${S}/cmemdrv.h ${D}${includedir}/linux/
}

KERNEL_MODULE_AUTOLOAD += "cmemdrv"
KERNEL_MODULE_PROBECONF += "cmemdrv"
module_conf_cmemdrv = "${@oe.utils.conditional("RGID_ON", "1", "options cmemdrv bsize=0x1f000000", "options cmemdrv bsize=0x20000000", d )}"

