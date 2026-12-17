SUMMARY = "Libcamera"
DESCRIPTION = "A complex camera support library for Linux, Android, and ChromeOS"
HOMEPAGE = "https://libcamera.org/"
BUGTRACKER = "https://gitlab.freedesktop.org/camera/libcamera/-/issues"
SECTION = "libs"
LICENSE = "GPL-2.0-or-later & LGPL-2.1-or-later"
LIC_FILES_CHKSUM = "\
    file://LICENSES/GPL-2.0-or-later.txt;md5=fed54355545ffd980b814dab4a3b312c \
    file://LICENSES/LGPL-2.1-or-later.txt;md5=2a4f4fd2128ea2f65047ee63fbca9f68 \
"
CVE_PRODUCT = ""

DEPENDS = "chrpath-native gnutls libevent libyaml python3-jinja2-native python3-ply-native python3-pyyaml-native"
DEPENDS:append = " libdrm libpisp libsdl2 python3-pybind11 udev tiff"
PV = "v0.8.0+upstream+git${SRCPV}"
SRC_URI = "git://gitlab.freedesktop.org/camera/libcamera.git;protocol=https;branch=master"
# nooelint: oelint.file.upstreamstatus oelint.file.patchsignedoff
SRC_URI:append = " \
    file://0001-ipa-rppx1-Add-tuning-file-for-imx708.patch \
    file://0002-ipa-rppx1-imx708-Add-CCM-tuning.patch \
    file://0003-ipa-rppx1-imx708-Populate-AGC-tuning.patch \
    file://0004-ipa-rppx1-imx708-Populate-AWB-tuning-parameters.patch \
    file://0005-ipa-rppx1-imx708-Add-LSC-tables-from-VC4-tuning-file.patch \
    file://0006-ipa-rppx1-Add-tuning-file-for-imx219.patch \
    file://0007-ipa-rppx1-imx219-Add-basic-AGC-AWB-CCM-tuning.patch \
    file://0008-ipa-rppx1-imx219-Add-LSC-tuning.patch \
    file://0009-ipa-rppx1-tuning-Follow-upstream-algorithm-and-mode-.patch \
    file://0010-libcamera-pipeline-rcar-gen4-Apply-controls-passed-t.patch \
    file://0011-ipa-rppx1-Add-manual-lens-control.patch \
    file://0012-ipa-rppx1-tuning-imx708-Add-lens-position-map.patch \
"
SRCREV = "8b48f906ecdd66c3e00b24394856163a17320510"
S = "${WORKDIR}/git"

PACKAGECONFIG[pycamera] = "-Dpycamera=enabled,-Dpycamera=disabled,python3 python3-pybind11"
PACKAGECONFIG[gst] = "-Dgstreamer=enabled,-Dgstreamer=disabled,gstreamer1.0 gstreamer1.0-plugins-base"
PACKAGECONFIG:append = " gst pycamera"
PACKAGES += "${PN}-gst ${PN}-pycamera"

FILES:${PN} += "${libexecdir}/libcamera/v4l2-compat.so"
FILES:${PN}-gst += "${libdir}/gstreamer-1.0"
FILES:${PN}-pycamera += "${PYTHON_SITEPACKAGES_DIR}/libcamera"

BBCLASSEXTEND = ""
LIBCAMERA_PIPELINES = "rcar-gen4"
EXTRA_OEMESON := "\
    --prefix=/usr/ \
    -Dpipelines=${LIBCAMERA_PIPELINES} \
    -Dipas=rppx1 \
    -Dcam=enabled \
    -Dpycamera=enabled \
    -Dtest=false \
    -Ddocumentation=disabled \
"

inherit meson pkgconfig python3native

do_configure:prepend() {
    sed -i -e 's|py_compile=True,||' ${S}/utils/codegen/ipc/mojo/public/tools/mojom/mojom/generate/template_expander.py
}

