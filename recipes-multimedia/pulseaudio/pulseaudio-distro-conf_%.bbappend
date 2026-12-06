# The PinePhone Pro's rt5640 sits on one I2S link (ff880000.i2s, simple-card)
# whose playback and capture share their clocks, so both directions have to
# run at the same rate. PulseAudio's default is 44100 Hz; audiod's
# audiod_internal_device_loading.json names no rate, so pcm_output came up at
# 44100 and pcm_input at 48000. Each works alone, but with capture running the
# sink cannot come back from suspend:
#
#   alsa-sink.c: Resume failed, couldn't restore original sample settings.
#
# and every playback stream then stalls. In a call, which records and plays at
# once, that was silence both ways: luneos-imsd played 17 frames of a VoWiFi
# call and nothing after, with RTP still arriving (5 Dec 2026). With both at
# 48000 a tone played on the loudspeaker was heard on the microphone through
# PulseAudio while both ran, and a call carried audio both ways.
do_install:append:pinephonepro() {
    install -d ${D}${sysconfdir}/pulse/daemon.conf.d
    printf 'default-sample-rate = 48000\nalternate-sample-rate = 48000\n' \
        > ${D}${sysconfdir}/pulse/daemon.conf.d/50-i2s-rate.conf
}
