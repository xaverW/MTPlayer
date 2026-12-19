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
    private String searchString = "";
    private String searchPodUrl = "";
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

    public String getSearchPodUrl() {
        return searchPodUrl;
    }

    public void setSearchPodUrl(String searchPodUrl) {
        this.searchPodUrl = searchPodUrl;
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
}
