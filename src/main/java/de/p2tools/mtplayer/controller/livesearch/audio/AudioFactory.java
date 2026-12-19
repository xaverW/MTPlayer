package de.p2tools.mtplayer.controller.livesearch.audio;

import com.fasterxml.jackson.databind.JsonNode;
import de.p2tools.mtplayer.controller.data.film.FilmDataMTP;
import de.p2tools.p2lib.mediathek.audiodata.AudioData;
import de.p2tools.p2lib.mediathek.audiodata.AudioDataXml;
import de.p2tools.p2lib.mediathek.download.DownloadFactory;
import de.p2tools.p2lib.mediathek.filmdata.FilmDataXml;

public class AudioFactory {
    private AudioFactory() {
    }

    public static JsonNode getValue(JsonNode node, String[] json) {
        JsonNode ret = node;

        for (String s : json) {
            if (ret.get(s) == null) {
                return null;
            }
            ret = ret.get(s);
        }

        return ret;
    }

    public static String cleanUrl(String url) {
        url = url.replaceAll(":", "%3A");
        url = url.replaceAll("\"", "%22");
        url = url.replaceAll("https%3A//", "https://");

        return url;
    }

    public static FilmDataMTP getFilmData(AudioData audioData) {
        FilmDataMTP filmData = new FilmDataMTP();

        for (int i = 0; i < AudioDataXml.MAX_ELEM; ++i) {
            switch (i) {
                case AudioDataXml.AUDIO_CHANNEL:
                    filmData.arr[FilmDataXml.FILM_CHANNEL] = audioData.getChannel();
                    break;
//                case AudioDataXml.AUDIO_GENRE:
//                    filmData.arr[FilmDataXml.FILM_THEME] = audioData.getGenre();
//                    break;
                case AudioDataXml.AUDIO_THEME:
                    filmData.arr[FilmDataXml.FILM_THEME] = audioData.getTheme();
                    break;
                case AudioDataXml.AUDIO_TITLE:
                    filmData.arr[FilmDataXml.FILM_TITLE] = audioData.getTitle();
                    break;
                case AudioDataXml.AUDIO_DATE:
                    filmData.arr[FilmDataXml.FILM_DATE] = audioData.arr[AudioDataXml.AUDIO_DATE];
                    break;
                case AudioDataXml.AUDIO_TIME:
                    filmData.arr[FilmDataXml.FILM_TIME] = audioData.arr[AudioDataXml.AUDIO_TIME];
                    break;
                case AudioDataXml.AUDIO_DURATION:
                    filmData.arr[FilmDataXml.FILM_DURATION] = audioData.arr[AudioDataXml.AUDIO_DURATION];
                    break;
                case AudioDataXml.AUDIO_SIZE_MB:
                    filmData.arr[FilmDataXml.FILM_SIZE] = audioData.arr[AudioDataXml.AUDIO_SIZE_MB];
                    break;
                case AudioDataXml.AUDIO_DESCRIPTION:
                    filmData.arr[FilmDataXml.FILM_DESCRIPTION] = audioData.getDescription();
                    break;
                case AudioDataXml.AUDIO_URL:
                    filmData.arr[FilmDataXml.FILM_URL] = audioData.getUrl();
                    break;
                case AudioDataXml.AUDIO_WEBSITE:
                    filmData.arr[FilmDataXml.FILM_WEBSITE] = audioData.getWebsite();
                    break;
                case AudioDataXml.AUDIO_NEW:
                    filmData.arr[FilmDataXml.FILM_NEW] = "";
                    break;
//                case AudioDataXml.AUDIO_PODCAST:
//                    filmData.arr[FilmDataXml.FILM_WEBSITE] = str;
//                    break;
//                case AudioDataXml.AUDIO_DOUBLE:
//                    filmData.arr[FilmDataXml.FILM_WEBSITE] = str;
//                    break;
            }
        }
        return filmData;
    }

    public static void setUrlSize(AudioData audioData) {
        if (audioData.arr[AudioDataXml.AUDIO_SIZE_MB].trim().isEmpty()) {
            audioData.arr[AudioDataXml.AUDIO_SIZE_MB] =
                    DownloadFactory.getContentLengthMB(audioData.arr[AudioDataXml.AUDIO_URL]);
        }
    }
}

