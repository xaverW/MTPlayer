package de.p2tools.mtplayer.controller.livesearch.audio;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.p2tools.mtplayer.controller.config.ProgConst;
import de.p2tools.mtplayer.controller.data.film.FilmDataMTP;
import de.p2tools.mtplayer.controller.livesearch.tools.LiveFactory;
import de.p2tools.p2lib.mediathek.audiodata.AudioData;
import de.p2tools.p2lib.mediathek.audiodata.AudioDataXml;
import de.p2tools.p2lib.mediathek.download.DownloadFactory;
import de.p2tools.p2lib.mediathek.download.MtHttpClient;
import de.p2tools.p2lib.mediathek.filmlistload.P2LoadFactory;
import de.p2tools.p2lib.tools.date.P2LDateTimeFactory;
import de.p2tools.p2lib.tools.log.P2Log;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;


public class SearchAudio {
    private static final String USER_AGENT_DEFAULT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:133.0) Gecko/20100101 Firefox/133.0";

    private SearchAudio() {
    }

    public static void searchAudio(AudioDto audioDto) {
        search(audioDto);
    }

    public static void searchEpisode(AudioDto audioDto) {
        searchEpisode(audioDto, "");
    }

    public static void searchEpisode(AudioDto audioDto, String pageUrl) {
        // pageUrl: https://www.ardsounds.de/episode/urn:ard:episode:3244a5fed39e330d/
        // urn:ard:episode:22a53f058bff23f5
        // api: https://api.ardaudiothek.de/graphql?query=query%20MediaCollectionEpisodesQuery(%24id%3AID!)%7Bitem(id%3A%24id)%7BmediaCollection(v%3AV6A)%7D%7D&variables=%7B%22id%22%3A%22urn%3Aard%3Aepisode%3A3244a5fed39e330d%22%7D

        AudioData audioData = new AudioData();
        if (pageUrl.isEmpty()) {
            pageUrl = audioDto.getSearchPodUrl();
        }
        if (!pageUrl.contains("episode/")) {
            return;
        }

        int idx = pageUrl.lastIndexOf("episode/") + "episode/".length();
        String id = pageUrl.substring(idx);
        if (id.endsWith("/")) {
            id = id.substring(0, id.length() - 1);
        }
        if (id.startsWith("/")) {
            id = id.substring(1);
        }
        id = id.replace(":", "%3A");

        String url = "https://api.ardaudiothek.de/graphql?query=query%20MediaCollectionEpisodesQuery(%24id%3AID!)%7B" +
                "item(id%3A%24id)%7BmediaCollection(v%3AV6A)%7D%7D&variables=%7B%22id%22%3A%22" +
                id +
                "%22%7D";


        final Request.Builder builder = new Request.Builder().url(url);
        builder.addHeader("User-Agent", USER_AGENT_DEFAULT);

        try (Response response = MtHttpClient.getInstance().getHttpClient().newCall(builder.build()).execute()) {
            ResponseBody body = response.body();

            if (body != null && response.isSuccessful()) {
                InputStream input = body.byteStream();
                InputStream is = P2LoadFactory.selectDecompressor(url, input);
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode jsonNode = objectMapper.readTree(is);


                audioData.arr[AudioDataXml.AUDIO_WEBSITE] = pageUrl;
                audioData.arr[AudioDataXml.AUDIO_PODCAST] = Boolean.FALSE.toString();

                JsonNode node;
                node = AudioFactory.getValue(jsonNode,
                        new String[]{"data", "item", "mediaCollection", "meta", "clipSourceName"});
                if (node != null) {
                    String channel = node.asText();
                    if (channel.isEmpty()) {
                        node = AudioFactory.getValue(jsonNode,
                                new String[]{"data", "item", "mediaCollection", "pluginData",
                                        "trackingPiano@all", "avContent", "av_institution"});
                        if (node != null) {
                            channel = node.asText();
                        }
                    }
                    audioData.arr[AudioDataXml.AUDIO_CHANNEL] = channel;
                }

                node = AudioFactory.getValue(jsonNode,
                        new String[]{"data", "item", "mediaCollection", "pluginData",
                                "trackingPiano@all", "avContent", "av_publisher"});
                if (node != null) {
                    audioData.arr[AudioDataXml.AUDIO_GENRE] = node.asText();
                }

                node = AudioFactory.getValue(jsonNode,
                        new String[]{"data", "item", "mediaCollection", "meta", "seriesTitle"});
                if (node != null) {
                    audioData.arr[AudioDataXml.AUDIO_THEME] = node.asText();
                }

                node = AudioFactory.getValue(jsonNode,
                        new String[]{"data", "item", "mediaCollection", "meta", "title"});
                if (node != null) {
                    audioData.arr[AudioDataXml.AUDIO_TITLE] = node.asText();
                }

                node = AudioFactory.getValue(jsonNode,
                        new String[]{"data", "item", "mediaCollection", "meta", "synopsis"});
                if (node != null) {
                    audioData.arr[AudioDataXml.AUDIO_DESCRIPTION] = node.asText();
                    if (audioData.arr[AudioDataXml.AUDIO_DESCRIPTION].length() > 300) {
                        audioData.arr[AudioDataXml.AUDIO_DESCRIPTION] = audioData.arr[AudioDataXml.AUDIO_DESCRIPTION].substring(0, 150);
                    }
                }

                node = AudioFactory.getValue(jsonNode,
                        new String[]{"data", "item", "mediaCollection", "meta", "durationSeconds"});
                if (node != null) {
                    audioData.arr[AudioDataXml.AUDIO_DURATION] = node.asText();
                }

                node = AudioFactory.getValue(jsonNode,
                        new String[]{"data", "item", "mediaCollection", "meta", "broadcastedOnDateTime"});
                if (node != null) {
                    getDate(node.asText(), audioData);
                }

                node = AudioFactory.getValue(jsonNode,
                        new String[]{"data", "item", "mediaCollection", "streams"});
                if (node != null) {
                    if (node.elements().hasNext()) {
                        JsonNode media = node.elements().next();

                        if (media != null && media.elements().hasNext()) {
                            JsonNode mp3 = media.elements().next();

                            if (mp3 != null && mp3.elements().hasNext()) {
                                node = AudioFactory.getValue(mp3.elements().next(), new String[]{"url"});
                                if (node != null) {
                                    String mp3Url = node.asText();
                                    if (!mp3Url.startsWith("https:")) {
                                        audioData.arr[AudioDataXml.AUDIO_URL] = "https:" + mp3Url;
                                    } else {
                                        audioData.arr[AudioDataXml.AUDIO_URL] = mp3Url;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (final Exception ex) {
            P2Log.errorLog(979858978, ex, "Url: " + url);
        }

        if (!audioData.getUrl().isEmpty()) {
            audioData.arr[AudioDataXml.AUDIO_SIZE_MB] =
                    DownloadFactory.getContentLengthMB(audioData.getUrl());

            FilmDataMTP filmData = AudioFactory.getFilmData(audioData);
            audioDto.getFilmList().add(filmData);
        }
    }

    private static void search(AudioDto audioDto) {
        // https://www.ardsounds.de/_next/data/eiKCZWRSdnlxlTM3nibB4/suche/werbung.json?searchString=werbung
        String url = "https://www.ardsounds.de/_next/data/eiKCZWRSdnlxlTM3nibB4/suche/werbung.json?searchString=" +
                audioDto.getSearchString();
        int sum = 0;

        final Request.Builder builder = new Request.Builder().url(url);
        builder.addHeader("User-Agent", "");

        try (Response response = MtHttpClient.getInstance().getHttpClient().newCall(builder.build()).execute()) {
            ResponseBody body = response.body();

            if (body != null && response.isSuccessful()) {
                InputStream input = body.byteStream();
                InputStream is = P2LoadFactory.selectDecompressor(url, input);
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode jsonNode = objectMapper.readTree(is);

                // Anzahl Episoden
                JsonNode sumNode;
                sumNode = AudioFactory.getValue(jsonNode,
                        new String[]{"pageProps", "initialData", "data", "search", "items", "totalCount"});
                if (sumNode != null) {
                    sum = sumNode.asInt();
                }
                sum = Math.min(sum, ProgConst.MAX_PODS_PER_CHANNEL);
                LiveFactory.setProgress(LiveFactory.CHANNEL.AUDIO, 0, sum);

                JsonNode itemNode = AudioFactory.getValue(jsonNode,
                        new String[]{"pageProps", "initialData", "data", "search", "items", "nodes"});
                if (itemNode != null) {
                    Iterator<JsonNode> children = itemNode.elements();
                    while (children.hasNext()) {
                        if (audioDto.isStop()) {
                            break;
                        }
//                        getPod(audioDto, children.next());
                        getPage(audioDto, children.next());
                    }
                }

                // ==============================
                // und noch weitere laden
                int offset = 0;
                while ((offset = offset + 12) < sum) {
                    if (audioDto.isStop()) {
                        break;
                    }
                    String strOffset = offset + ""; // die sind vorher!!
                    readNextPods(audioDto, strOffset);
                }
            }
        } catch (final Exception ex) {
            P2Log.errorLog(979858978, ex, "Url: " + url);
        }
    }

    private static void readNextPods(AudioDto audioDto, String offset) {
        String url = "https://api.ardaudiothek.de/graphql?query=query%20SearchQuery" +
                "(%24query%3AString%2C%24offset%3AInt%2C%24limit%3AInt%2C%24type%3ASearchType%20%3D%20All)" +
                "%7Bsearch(query%3A%24query%2Coffset%3A%24offset%2Climit%3A%24limit%2Ctype%3A%24type)" +
                "%7Btracking%20items%7Btracking%20totalCount%20nodes%7Bid%20coreId%20assetId%20title%20" +
                "tracking%20path%20publishDate%20duration%20itemType%20image%7Burl%20url1X1%20description%20" +
                "attribution%7Daudios%7Burl%20mimeType%20downloadUrl%20allowDownload%7DprogramSet%7B" +
                "id%20coreId%20title%20path%20publicationService%7Bid%20coreId%20" +
                "title%20path%20organizationName%7D%7D%7D%7D%7D%7D&variables=%7B%22" +
                "query%22%3A%22" +
                audioDto.getSearchString() +
                "%22%2C%22offset%22%3A" +
                offset +
                "%2C%22limit%22%3A12%7D";

        // /sendung/1live-99-problems-mit-felix-lobrecht/urn:ard:show:76757e1eb4ba4ac6/

        final Request.Builder builder = new Request.Builder().url(url);
        builder.addHeader("User-Agent", USER_AGENT_DEFAULT);
        // Response response = MtHttpClient.getInstance().getHttpClient().newCall(builder.build()).execute();

        try (Response response = MtHttpClient.getInstance().getHttpClient().newCall(builder.build()).execute()) {
            ResponseBody body = response.body();

            if (body != null && response.isSuccessful()) {
                InputStream input = body.byteStream();
                InputStream is = P2LoadFactory.selectDecompressor(url, input);
                ObjectMapper objectMapper = new ObjectMapper();

                JsonNode jsonNode = objectMapper.readTree(is);

                JsonNode itemNode = AudioFactory.getValue(jsonNode,
                        new String[]{"data", "search", "items", "nodes"});
                if (itemNode != null) {
                    Iterator<JsonNode> children = itemNode.elements();
                    while (children.hasNext()) {
                        if (audioDto.isStop()) {
                            break;
                        }
//                        getPod(audioDto, children.next());
                        getPage(audioDto, children.next());
                    }
                }
            }
        } catch (final Exception ex) {
            P2Log.errorLog(626541254, ex, "Url: " + url);
        }
    }

    private static void getPage(AudioDto audioDto, JsonNode jsonNode) {
        LiveFactory.setProgress(LiveFactory.CHANNEL.AUDIO, audioDto.getFilmList().size());

        String strAssetId = "";
        JsonNode urlNode = AudioFactory.getValue(jsonNode, new String[]{"assetId"});
        if (urlNode != null) {
            strAssetId = urlNode.asText();
        }
        // https://www.ardsounds.de/episode/urn:ard:episode:3244a5fed39e330d/
        if (!strAssetId.isEmpty()) {
            strAssetId = "https://www.ardsounds.de/episode/" + strAssetId;
            searchEpisode(audioDto, strAssetId);
        }
    }

//    private static boolean getPod(AudioDto audioDto, JsonNode jsonNode) {
//        LiveFactory.setProgress(LiveFactory.CHANNEL.AUDIO, audioDto.getFilmList().size());
//
//        String strMp3Url = "";
//        Iterator<JsonNode> urls = jsonNode.get("audios").elements();
//        if (urls != null && urls.hasNext()) {
//            JsonNode urlNode = urls.next();
//            if (urlNode != null) {
//                JsonNode uNode = AudioFactory.getValue(urlNode, new String[]{"url"});
//                if (uNode != null) {
//                    strMp3Url = uNode.asText();
//                }
//            }
//        }
//        if (strMp3Url.isEmpty()) {
//            JsonNode urlNode = AudioFactory.getValue(jsonNode, new String[]{"audios", "url"});
//            if (urlNode != null) {
//                strMp3Url = urlNode.asText();
//            }
//        }
//        if (strMp3Url.isEmpty()) {
//            return false;
//        }
//        if (strMp3Url.contains("?")) {
//            strMp3Url = strMp3Url.substring(0, strMp3Url.indexOf("?"));
//        }
//
//        String strChannel = "";
//        JsonNode channelNode = AudioFactory.getValue(jsonNode,
//                new String[]{"programSet", "publicationService", "title"});
//        if (channelNode != null) {
//            strChannel = channelNode.asText().trim();
//        }
//
//        String strTheme = "";
//        JsonNode themeNode = AudioFactory.getValue(jsonNode, new String[]{"programSet", "title"});
//        if (themeNode != null) {
//            strTheme = themeNode.asText().trim();
//        }
//
//        String strTitle = "";
//        JsonNode titleNode = AudioFactory.getValue(jsonNode, new String[]{"title"});
//        if (titleNode != null) {
//            strTitle = titleNode.asText().trim();
//        }
//
//        String strDescription = "";
//        JsonNode descriptionNode = AudioFactory.getValue(jsonNode, new String[]{"summary"});
//        if (descriptionNode != null) {
//            strTitle = descriptionNode.asText().trim();
//            if (!strTitle.isEmpty()) {
//                strDescription = strTitle;
//            }
//        }
//
//        String strDuration = "";
//        JsonNode durationNode = AudioFactory.getValue(jsonNode, new String[]{"duration"});
//        if (durationNode != null) {
//            strDuration = durationNode.asText().trim();
//        }
//
//        String strDate = "";
//        JsonNode dateNode = AudioFactory.getValue(jsonNode, new String[]{"publishDate"});
//        if (dateNode != null) {
//            strDate = dateNode.asText().trim();
//        }
//
//        String strWebsite = "";
//        JsonNode episodenUrl = AudioFactory.getValue(jsonNode, new String[]{"assetId"});
//        if (episodenUrl != null) {
//            String epiUrl = episodenUrl.asText().trim();
//            if (!epiUrl.isEmpty()) {
//                // Serien-Url
//                // https://www.ardsounds.de/episode/urn:ard:episode:3244a5fed39e330d/
//                // https://www.ardsounds.de/episode/
//                strWebsite = "https://www.ardsounds.de/episode/" + epiUrl;
//            }
//        }
//
//        strMp3Url = strMp3Url.trim();
//        if (!strMp3Url.isEmpty()) {
//            AudioData audioData = new AudioData();
//            audioData.arr[AudioDataXml.AUDIO_CHANNEL] = strChannel.trim().isEmpty() ? "ARD" : strChannel.trim();
//            // Filmliste verwendet genre als theme
//            audioData.arr[AudioDataXml.AUDIO_GENRE] = strTheme.trim();
//            audioData.arr[AudioDataXml.AUDIO_THEME] = strTheme.trim();
//
//            audioData.arr[AudioDataXml.AUDIO_DATE] = strDate.trim();
//            audioData.arr[AudioDataXml.AUDIO_TITLE] = strTitle.trim();
//
//            audioData.arr[AudioDataXml.AUDIO_WEBSITE] = strWebsite.trim();
//            audioData.arr[AudioDataXml.AUDIO_DESCRIPTION] = strDescription.trim();
//            audioData.arr[AudioDataXml.AUDIO_DURATION] = strDuration.trim();
//            getDate(strDate, audioData);
//
//            audioData.arr[AudioDataXml.AUDIO_URL] = strMp3Url;
//            audioData.arr[AudioDataXml.AUDIO_PODCAST] = Boolean.FALSE.toString();
//
//            FilmDataMTP filmData = AudioFactory.getFilmData(audioData);
//            audioDto.getFilmList().add(filmData);
//            return true;
//        }
//
//        return false;
//    }

    private static void getDate(String date, AudioData audioData) {
        // "2026-03-27T15:00:00+01:00"
        LocalDateTime localDate;
        try {
            if (date.isEmpty()) {
                localDate = LocalDateTime.MIN;
            } else {
                localDate = LocalDateTime.parse(date, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            }
        } catch (Exception ex) {
            localDate = LocalDateTime.now();
        }
        audioData.arr[AudioDataXml.AUDIO_DATE] = P2LDateTimeFactory.toStringDate(localDate);
        audioData.arr[AudioDataXml.AUDIO_TIME] = P2LDateTimeFactory.toStringTimeSecond(localDate);
    }
}
