/*
 * P2Tools Copyright (C) 2023 W. Xaver W.Xaver[at]googlemail.com
 * https://www.p2tools.de/
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or any later version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with this program. If
 * not, see <http://www.gnu.org/licenses/>.
 */


package de.p2tools.mtplayer.controller.livesearch.audio;

import de.p2tools.mtplayer.controller.data.film.FilmDataMTP;

import java.util.ArrayList;

public class AudioDto {
//    private String firstUrl = "";
//
//    private String genreUrl = "";
//    private String genre = "";
//
//    private String websiteUrl = "";
//    private String titleId = "";
//    private String podId = "";
//
//    private String channel = "";
//    private String theme = "";
//    private String title = "";
//    private String dateTime = "";
//    private String duration = "";
//    private String description = "";
//    private String mp3Url = "";

    private String searchString = "";
    private final ArrayList<FilmDataMTP> filmList = new ArrayList<>();
    private boolean stop = false;

    public AudioDto() {
    }

    public void init() {
        searchString = "";
        filmList.clear();
        stop = false;
    }

    public String getSearchString() {
        return searchString;
    }

    public void setSearchString(String searchString) {
        this.searchString = searchString;
    }

    public ArrayList<FilmDataMTP> getFilmList() {
        return filmList;
    }

    public boolean isStop() {
        return stop;
    }

    public void setStop(boolean stop) {
        this.stop = stop;
    }


//    public String getFirstUrl() {
//        return firstUrl;
//    }
//
//    public void setFirstUrl(String firstUrl) {
//        this.firstUrl = firstUrl;
//    }
//
//    public String getGenreUrl() {
//        return genreUrl;
//    }
//
//    public void setGenreUrl(String genreUrl) {
//        this.genreUrl = genreUrl;
//    }
//
//    public String getGenre() {
//        return genre;
//    }
//
//    public void setGenre(String genre) {
//        this.genre = genre;
//    }
//
//    public String getWebsiteUrl() {
//        return websiteUrl;
//    }
//
//    public void setWebsiteUrl(String websiteUrl) {
//        this.websiteUrl = websiteUrl;
//    }
//
//    public String getTitleId() {
//        return titleId;
//    }
//
//    public void setTitleId(String titleId) {
//        this.titleId = titleId;
//    }
//
//    public String getPodId() {
//        return podId;
//    }
//
//    public void setPodId(String podId) {
//        this.podId = podId;
//    }
//
//    public String getChannel() {
//        return channel;
//    }
//
//    public void setChannel(String channel) {
//        this.channel = channel;
//    }
//
//    public String getTheme() {
//        return theme;
//    }
//
//    public void setTheme(String theme) {
//        if (theme.isEmpty() || theme.equals("null")) {
//            this.theme = "ARD";
//        } else {
//            this.theme = theme;
//        }
//    }

//    public String getTitle() {
//        return title;
//    }
//
//    public void setTitle(String title) {
//        if (title.isEmpty() || title.equals("null")) {
//            this.title = "ARD";
//        } else {
//            this.title = title;
//        }
//    }
//
//    public String getDateTime() {
//        return dateTime;
//    }
//
//    public void setDateTime(String dateTime) {
//        this.dateTime = dateTime;
//    }
//
//    public String getDescription() {
//        return description;
//    }
//
//    public void setDescription(String description) {
//        this.description = description;
//    }
//
//    public String getDuration() {
//        return duration;
//    }
//
//    public void setDuration(String duration) {
//        this.duration = duration;
//    }
//
//    public String getMp3Url() {
//        return mp3Url;
//    }
//
//    public void setMp3Url(String mp3Url) {
//        this.mp3Url = mp3Url;
//        if (this.mp3Url.equals("null")) {
//            this.mp3Url = "";
//        }
//    }
}
