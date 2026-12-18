package de.p2tools.mtplayer.controller.livesearch;

import de.p2tools.mtplayer.controller.config.ProgConfig;
import de.p2tools.mtplayer.controller.livesearch.audio.AudioDto;
import de.p2tools.mtplayer.controller.livesearch.audio.SearchAudio;
import de.p2tools.mtplayer.controller.livesearch.tools.LiveFactory;
import de.p2tools.p2lib.mediathek.filmdata.FilmData;
import de.p2tools.p2lib.tools.log.P2Log;

public class LiveSearchAudio {

    public LiveSearchAudio() {
    }

    public void loadLive(AudioDto audioDto) {
        LiveFactory.setProgressWait(LiveFactory.CHANNEL.AUDIO);
        audioDto.init();
        audioDto.setSearchString(ProgConfig.LIVE_FILM_GUI_SEARCH_AUDIO.getValue());

        SearchAudio.searchAudio(audioDto);

//        for (int i = 0; i < audioDto.getSiteDtos().size(); ++i) {
//            if (audioDto.isStop()) {
//                break;
//            }
//
//            LiveFactory.setProgress(LiveFactory.CHANNEL.AUDIO, i + 1, audioDto.getSiteDtos().size());
//        }
        addFilm(audioDto);
    }

    public void loadUrl(AudioDto audioDto) {
        LiveFactory.setProgressWait(LiveFactory.CHANNEL.AUDIO);
        String url = ProgConfig.LIVE_FILM_GUI_SEARCH_URL_AUDIO.get().trim();
        P2Log.sysLog("Filme suchen: " + url);
        audioDto.init();

        SearchAudio.searchEpisode(audioDto);
        addFilm(audioDto);
    }

    private void addFilm(AudioDto audioDto) {
        audioDto.getFilmList().forEach(FilmData::init);
        LiveFactory.addToList(audioDto.getFilmList());
        LiveFactory.setProgressNull(LiveFactory.CHANNEL.AUDIO);
        P2Log.sysLog("Filme gefunden: " + audioDto.getFilmList().size());
    }
}
