package de.p2tools.mtplayer.controller.livesearch.tools;

import de.p2tools.mtplayer.controller.config.ProgData;
import de.p2tools.mtplayer.controller.config.ProgInfos;
import de.p2tools.mtplayer.controller.config.ProxyFactory;
import de.p2tools.mtplayer.controller.data.abo.AboFactory;
import de.p2tools.mtplayer.controller.data.film.FilmDataMTP;
import de.p2tools.p2lib.alert.P2Alert;
import de.p2tools.p2lib.mediathek.filmdata.FilmData;
import de.p2tools.p2lib.mediathek.filmdata.FilmDataXml;
import de.p2tools.p2lib.tools.log.P2Log;
import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

public class LiveFactory {
    public static final int MAX_SEARCH_FILM = 250;
    private static final int TIMEOUT_LENGTH = 2000;
    public static int PROGRESS_NULL = -1;
    public static double PROGRESS_WAIT = -0.5;
    private static final DoubleProperty progressPropertyARD = new SimpleDoubleProperty(PROGRESS_NULL);
    private static final DoubleProperty progressPropertyARTE = new SimpleDoubleProperty(PROGRESS_NULL);
    private static final DoubleProperty progressPropertyZDF = new SimpleDoubleProperty(PROGRESS_NULL);
    private static final DoubleProperty progressPropertyAUDIO = new SimpleDoubleProperty(PROGRESS_NULL);
    private static final IntegerProperty ardMax = new SimpleIntegerProperty(0);
    private static final IntegerProperty ardAct = new SimpleIntegerProperty(0);
    private static final IntegerProperty zdfMax = new SimpleIntegerProperty(0);
    private static final IntegerProperty zdfAct = new SimpleIntegerProperty(0);
    private static final IntegerProperty arteMax = new SimpleIntegerProperty(0);
    private static final IntegerProperty arteAct = new SimpleIntegerProperty(0);
    private static final IntegerProperty audioMax = new SimpleIntegerProperty(0);
    private static final IntegerProperty audioAct = new SimpleIntegerProperty(0);

    public enum CHANNEL {ARD, ZDF, ARTE, AUDIO}

    private LiveFactory() {
    }

    public static void addToList(List<FilmDataMTP> list) {
        // nur Filme die noch nicht in der Liste sind, einfügen
        HashSet<String> hashSet = new HashSet<>();
        Platform.runLater(() -> {
            if (list.isEmpty()) {
                // dann hats nicht geklappt
                P2Alert.showErrorAlert("Film suchen", "Es konnte kein Film gefunden werden.");
                return;
            }

            ProgData.getInstance().liveFilmFilterWorker.getLiveFilmList().forEach(filmDataMTP -> {
                hashSet.add(getHash(filmDataMTP));
            });

            list.forEach(filmDataMTP -> {
                if (!hashSet.contains(getHash(filmDataMTP))) {
                    hashSet.add(getHash(filmDataMTP));
                    ProgData.getInstance().liveFilmFilterWorker.getLiveFilmList().importFilmOnlyWithNr(filmDataMTP);
                }
            });

            AboFactory.setAboForList(false, ProgData.getInstance().liveFilmFilterWorker.getLiveFilmList());
        });
    }

    private static String getHash(FilmDataMTP filmDataMTP) {
        return filmDataMTP.getChannel() + filmDataMTP.getTitle() + filmDataMTP.getUrl();
    }

    public static void setFilmSize(FilmDataMTP film) {
        try {
            final URL url = new URL(film.getUrl());
            final long size = getContentLength(url); // Byte
            film.arr[FilmDataXml.FILM_SIZE] = size / 1000 / 1000 + "";
        } catch (Exception ex) {
            P2Log.errorLog(959874501, ex, "setFilmSize");
        }
    }

    public static long getContentLength(final URL url) {
        long ret = -1;
        HttpURLConnection connection = null;
        try {
            connection = ProxyFactory.getUrlConnection(url);
            connection.setRequestProperty("User-Agent", ProgInfos.getUserAgent());
            connection.setReadTimeout(TIMEOUT_LENGTH);
            connection.setConnectTimeout(TIMEOUT_LENGTH);
            if (connection.getResponseCode() < HttpURLConnection.HTTP_BAD_REQUEST) {
                ret = connection.getContentLengthLong();
            }
            // alles unter 300k sind Playlisten, ...
            if (ret < 300 * 1000) {
                ret = -1;
            }
        } catch (final Exception ex) {
            ret = -1;
            P2Log.errorLog(915254789, ex);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
        return ret;
    }


    public static void setProgress(CHANNEL channel, double count, int max) {
        final double progress = count / max;
        switch (channel) {
            case ARD -> Platform.runLater(() -> {
                ardMax.set(max);
                ardAct.set((int) count);
                progressPropertyARD.setValue(progress);
            });
            case ARTE -> Platform.runLater(() -> {
                arteMax.set(max);
                arteAct.set((int) count);
                progressPropertyARTE.setValue(progress);
            });
            case ZDF -> Platform.runLater(() -> {
                zdfMax.set(max);
                zdfAct.set((int) count);
                progressPropertyZDF.setValue(progress);
            });
            case AUDIO -> Platform.runLater(() -> {
                audioMax.set(max);
                audioAct.set((int) count);
                progressPropertyAUDIO.setValue(progress);
            });
        }
        P2Log.debugLog("Filme suchen: " + progress);
    }

    public static void setProgress(CHANNEL channel, double count) {
        switch (channel) {
            case ARD -> Platform.runLater(() -> {
                ardAct.set((int) count);
                progressPropertyARD.setValue(count / ardMax.get());
            });
            case ARTE -> Platform.runLater(() -> {
                arteAct.set((int) count);
                progressPropertyARTE.setValue(count / arteMax.get());
            });
            case ZDF -> Platform.runLater(() -> {
                zdfAct.set((int) count);
                progressPropertyZDF.setValue(count / zdfMax.get());
            });
            case AUDIO -> Platform.runLater(() -> {
                audioAct.set((int) count);
                progressPropertyAUDIO.setValue(count / audioMax.get());
            });
        }
    }

    public static void setProgressWait(CHANNEL channel) {
        switch (channel) {
            case ARD -> Platform.runLater(() -> {
                ardMax.set(0);
                ardAct.set(0);
                progressPropertyARD.setValue(PROGRESS_WAIT);
            });
            case ARTE -> Platform.runLater(() -> {
                arteMax.set(0);
                arteAct.set(0);
                progressPropertyARTE.setValue(PROGRESS_WAIT);
            });
            case ZDF -> Platform.runLater(() -> {
                zdfMax.set(0);
                zdfAct.set(0);
                progressPropertyZDF.setValue(PROGRESS_WAIT);
            });
            case AUDIO -> Platform.runLater(() -> {
                audioMax.set(0);
                audioAct.set(0);
                progressPropertyAUDIO.setValue(PROGRESS_WAIT);
            });
        }
    }

    public static void setProgressNull(CHANNEL channel) {
        switch (channel) {
            case ARD -> Platform.runLater(() -> LiveFactory.progressPropertyARD.setValue(PROGRESS_NULL));
            case ARTE -> Platform.runLater(() -> LiveFactory.progressPropertyARTE.setValue(PROGRESS_NULL));
            case ZDF -> Platform.runLater(() -> LiveFactory.progressPropertyZDF.setValue(PROGRESS_NULL));
            case AUDIO -> Platform.runLater(() -> LiveFactory.progressPropertyAUDIO.setValue(PROGRESS_NULL));
        }
    }

    public static DoubleProperty getProgressProperty(CHANNEL channel) {
        switch (channel) {
            case ARTE -> {
                return progressPropertyARTE;
            }
            case ZDF -> {
                return progressPropertyZDF;
            }
            case AUDIO -> {
                return progressPropertyAUDIO;
            }
            default -> {
                return progressPropertyARD;
            }
        }
    }

    public static IntegerProperty getMaxProperty(CHANNEL channel) {
        switch (channel) {
            case ARTE -> {
                return arteMax;
            }
            case ZDF -> {
                return zdfMax;
            }
            case AUDIO -> {
                return audioMax;
            }
            default -> {
                return ardMax;
            }
        }
    }

    public static IntegerProperty getActProperty(CHANNEL channel) {
        switch (channel) {
            case ARTE -> {
                return arteAct;
            }
            case ZDF -> {
                return zdfAct;
            }
            case AUDIO -> {
                return audioAct;
            }
            default -> {
                return ardAct;
            }
        }
    }

    public static Optional<Document> loadPage(final String url) {
        JsoupConnection jsoupConnection = new JsoupConnection();
        try {
            final Document document = jsoupConnection.getDocumentTimeoutAfter(url,
                    (int) TimeUnit.SECONDS.toMillis(60));
            return Optional.of(document);
        } catch (final IOException ex) {
            P2Log.errorLog(965654120, ex, "loadPage: " + url);
        }

        return Optional.empty();
    }

    public static String getUrl(String url) throws IOException, InterruptedException {
        URI uri = URI.create(url);
        HttpRequest request = HttpRequest.newBuilder(uri).build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString()).body();
    }

    public static void addUrlSubtitle(FilmData film, String url) {
        film.arr[FilmData.FILM_URL_SUBTITLE] = url;
    }

    public static void addUrlKlein(FilmData film, String url) {
        film.arr[FilmDataXml.FILM_URL_SMALL] = url.isEmpty() ? "" : getKlein(film.arr[FilmDataXml.FILM_URL], url);
    }

    public static void addUrlHd(FilmData film, String url) {
        film.arr[FilmDataXml.FILM_URL_HD] = url.isEmpty() ? "" : getKlein(film.arr[FilmDataXml.FILM_URL], url);
    }

    private static String getKlein(String url1, String url2) {
        String ret = "";
        boolean diff = false;
        for (int i = 0; i < url2.length(); ++i) {
            if (url1.length() > i) {
                if (url1.charAt(i) != url2.charAt(i)) {
                    if (!diff) {
                        ret = i + "|";
                    }
                    diff = true;
                }
            } else {
                diff = true;
            }
            if (diff) {
                ret += url2.charAt(i);
            }
        }
        return ret;
    }
}
