/*
 * MTPlayer Copyright (C) 2017 W. Xaver W.Xaver[at]googlemail.com
 * https://www.p2tools.de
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

package de.p2tools.mtplayer.gui;

import de.p2tools.mtplayer.MTPlayerController;
import de.p2tools.mtplayer.MTPlayerFactory;
import de.p2tools.mtplayer.controller.config.PShortKeyFactory;
import de.p2tools.mtplayer.controller.config.PShortcut;
import de.p2tools.mtplayer.controller.config.ProgConfig;
import de.p2tools.mtplayer.controller.config.ProgData;
import de.p2tools.mtplayer.controller.data.blackdata.BlacklistFactory;
import de.p2tools.mtplayer.controller.data.bookmark.BookmarkFactory;
import de.p2tools.mtplayer.controller.data.film.FilmDataMTP;
import de.p2tools.mtplayer.controller.data.film.FilmPlayFactory;
import de.p2tools.mtplayer.controller.data.film.FilmSaveFactory;
import de.p2tools.mtplayer.controller.filter.FilmFilter;
import de.p2tools.mtplayer.controller.filter.film.AudioFilterSamples;
import de.p2tools.mtplayer.controller.picon.PIconFactory;
import de.p2tools.mtplayer.gui.dialog.BookmarkDialogController;
import de.p2tools.p2lib.guitools.P2GuiTools;
import de.p2tools.p2lib.ikonli.P2IconFactory;
import de.p2tools.p2lib.mediathek.filmdata.FilmData;
import de.p2tools.p2lib.tools.shortcut.P2ShortcutWorker;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Optional;


public class AudioMenu {
    final private VBox vBox;
    final private ProgData progData;
    private FilmFilter storedActFilterSettings = null;
    private static final String FILM_FILTER_BOOKMARK_TEXT = "Alle angelegte Bookmarks anzeigen\n" +
            "der zweite Klick stellt den\n" +
            "eingestellten Filter wieder her";
    private static final String FILM_SHOW_BOOKMARK_TEXT = "Alle Bookmarks in einem Dialog anzeigen";

    public AudioMenu(VBox vBox) {
        this.vBox = vBox;
        progData = ProgData.getInstance();
    }

    public void init() {
        vBox.getChildren().clear();

        initFilmMenu();
        initButton();
    }

    private void initButton() {
        // Button
        VBox vBoxSpace = new VBox();
        vBoxSpace.setMaxHeight(0);
        vBoxSpace.setMinHeight(0);
        vBox.getChildren().add(vBoxSpace);

        final ToolBarButton btPlay = new ToolBarButton(vBox,
                "Abspielen", "Markiertes Audio abspielen",
                P2IconFactory.P2ICON.P2_BTN_PLAY_B.getFontIcon());
        final ToolBarButton btPlayAll = new ToolBarButton(vBox,
                "Alle Abspielen", "Alle markierten Audios abspielen",
                P2IconFactory.P2ICON.P2_BTN_PLAY_ALL_B.getFontIcon());
        final ToolBarButton btSave = new ToolBarButton(vBox,
                "Speichern", "Markiertes Audio speichern",
                P2IconFactory.P2ICON.P2_BTN_RECORD_B.getFontIcon());

        btPlay.setOnAction(a -> {
            final Optional<FilmDataMTP> filmSelection = ProgData.getInstance().audioGuiController.getSel(true, true);
            if (filmSelection.isPresent()) {
                FilmPlayFactory.playFilm(true, filmSelection.get());
                progData.audioGuiController.tableView.refresh();
                progData.audioGuiController.tableView.requestFocus();
            }
        });
        btPlayAll.setOnAction(a -> {
            FilmPlayFactory.playFilmList(true, ProgData.getInstance().audioGuiController.getSelList(true));
            progData.audioGuiController.tableView.refresh();
            progData.audioGuiController.tableView.requestFocus();
        });
        btSave.setOnAction(a -> {
            FilmSaveFactory.saveAudioList();
            progData.audioGuiController.tableView.refresh();
            progData.audioGuiController.tableView.requestFocus();
        });

        vBoxSpace = new VBox();
        vBoxSpace.setMaxHeight(10);
        vBoxSpace.setMinHeight(10);
        vBox.getChildren().add(vBoxSpace);

        final ToolBarButton btBookmark = new ToolBarButton(vBox,
                "Bookmarks anlegen", "Bookmarks für die markierten Filme anlegen",
                P2IconFactory.P2ICON.P2_BTN_BOOKMARK_ADD_B.getFontIcon());
        final ToolBarButton btDelBookmark = new ToolBarButton(vBox,
                "Bookmarks löschen", "Bookmarks für die markierten Filme löschen",
                P2IconFactory.P2ICON.P2_BTN_BOOKMARK_DEL_B.getFontIcon());
        final ToolBarButton btDelAllBookmark = new ToolBarButton(vBox,
                "Alle Bookmarks löschen", "Alle angelegten Bookmarks löschen",
                P2IconFactory.P2ICON.P2_BTN_BOOKMARK_DEL_B.getFontIcon());
        final ToolBarButton btFilterBookmark = new ToolBarButton(vBox,
                "Bookmarks anzeigen", FILM_FILTER_BOOKMARK_TEXT,
                P2IconFactory.P2ICON.P2_BTN_BOOKMARK_SHOW_B.getFontIcon());
        final ToolBarButton btShowBookmark = new ToolBarButton(vBox,
                "Alle Bookmarks anzeigen", FILM_SHOW_BOOKMARK_TEXT,
                PIconFactory.PICON.TOOLBAR_BTN_BOOKMARK_SHOW_DIALOG.getFontIcon());

        btBookmark.setOnAction(a -> {
            BookmarkFactory.addBookmarkList(true, progData.audioGuiController.getSelList(true));
            progData.audioGuiController.tableView.refresh();
            progData.audioGuiController.tableView.requestFocus();
            ;
        });
        btDelBookmark.setOnAction(a -> {
            BookmarkFactory.removeBookmarkList(progData.audioGuiController.getSelList(true));
            progData.audioGuiController.tableView.refresh();
            progData.audioGuiController.tableView.requestFocus();
        });
        btDelAllBookmark.setOnAction(a -> {
            BookmarkFactory.deleteAll(progData.primaryStage, true, true);
            progData.audioGuiController.tableView.refresh();
            progData.audioGuiController.tableView.requestFocus();
        });

        btFilterBookmark.setOnAction(a -> {
            FilmFilter sf = progData.filterWorkerAudio.getActFilterSettings();
            FilmFilter bookmarkFilter = AudioFilterSamples.getBookmarkFilter();

            if (sf.isSame(bookmarkFilter)) {
                // dann ist der BlackFilter aktiv, dann zurückschalten
                if (storedActFilterSettings != null) {
                    // dann haben wir einen gespeicherten Filter
                    storedActFilterSettings.setOnlyBookmark(false); // falls der eingeschaltet war
                    progData.filterWorkerAudio.setActFilterSettings(storedActFilterSettings);
                    storedActFilterSettings = null;

                } else {
                    // dann gibts keinen gespeicherten, dann einfach löschen
                    progData.filterWorkerAudio.getActFilterSettings().clearFilter();
                }

            } else {
                // dann ist es ein anderer Filter, Black einschalten und ActFilter merken
                storedActFilterSettings = progData.filterWorkerAudio.getActFilterSettings().getCopy();
                progData.filterWorkerAudio.setActFilterSettings(bookmarkFilter);
            }

            progData.audioGuiController.tableView.refresh();
            progData.audioGuiController.tableView.requestFocus();
        });
        btShowBookmark.setOnAction(a -> {
            if (progData.bookmarkDialogController != null) {
                // dann läuft er schon
                progData.bookmarkDialogController.showDialog();
            } else {
                new BookmarkDialogController(progData);
            }
        });

        vBox.getChildren().add(P2GuiTools.getDistanceH(10));
    }

    private void initFilmMenu() {
        final MenuButton mb = new MenuButton("");
        mb.setTooltip(new Tooltip("Audiomenü anzeigen"));
        mb.setGraphic(P2IconFactory.P2ICON.P2__TAB_MENU.getFontIcon());
        mb.getStyleClass().addAll("pFuncBtn", "btnProgMenu", "btnProgMenuSmall");

        final MenuItem mbPlay = new MenuItem("Audio abspielen");
        mbPlay.setOnAction(a -> {
            if (!MTPlayerController.TAB_AUDIO_ON.get()) {
                return;
            }
            final Optional<FilmDataMTP> filmSelection = ProgData.getInstance().audioGuiController.getSel(true, true);
            filmSelection.ifPresent(filmDataMTP -> FilmPlayFactory.playFilm(true, filmDataMTP));
        });
        P2ShortcutWorker.addShortCut(mbPlay, PShortcut.SHORTCUT_PLAY_FILM);

        final MenuItem mbPlayAll = new MenuItem("Alle markierten Audios abspielen");
        mbPlayAll.setOnAction(a -> {
            if (!MTPlayerController.TAB_AUDIO_ON.get()) {
                return;
            }
            FilmPlayFactory.playFilmList(true, ProgData.getInstance().audioGuiController.getSelList(true));
        });
        P2ShortcutWorker.addShortCut(mbPlayAll, PShortcut.SHORTCUT_PLAY_FILM_ALL);

        final MenuItem mbSave = new MenuItem("Audios speichern");
        mbSave.setOnAction(e -> {
            if (!MTPlayerController.TAB_AUDIO_ON.get()) {
                return;
            }
            FilmSaveFactory.saveAudioList();
        });
        P2ShortcutWorker.addShortCut(mbSave, PShortcut.SHORTCUT_SAVE_FILM);

        mb.getItems().addAll(mbPlay, mbPlayAll, mbSave);


        mb.getItems().add(new SeparatorMenuItem());
        final MenuItem miFilmShown = new MenuItem("Audio als gesehen markieren");
        miFilmShown.setOnAction(a -> {
            if (!MTPlayerController.TAB_AUDIO_ON.get()) {
                return;
            }
            progData.audioGuiController.setFilmShown(true);
        });
        P2ShortcutWorker.addShortCut(miFilmShown, PShortcut.SHORTCUT_FILM_SHOWN);

        final MenuItem miFilmNotShown = new MenuItem("Audio als ungesehen markieren");
        miFilmNotShown.setOnAction(a -> {
            if (!MTPlayerController.TAB_AUDIO_ON.get()) {
                return;
            }
            progData.audioGuiController.setFilmShown(false);
        });
        P2ShortcutWorker.addShortCut(miFilmNotShown, PShortcut.SHORTCUT_FILM_NOT_SHOWN);
        mb.getItems().addAll(miFilmShown, miFilmNotShown);


        final MenuItem miFilmInfo = new MenuItem("Audioinformation anzeigen" +
                PShortKeyFactory.SHORT_CUT_LEER + PShortcut.SHORTCUT_INFO_FILM.getActShortcut());
        miFilmInfo.setOnAction(a -> {
            progData.audioGuiController.showFilmInfo();
        });
        mb.getItems().addAll(miFilmInfo);
        mb.getItems().addAll(copyInfos(progData));


        mb.getItems().add(new SeparatorMenuItem());
        final MenuItem miFilmMediaCollection = new MenuItem("Audio in der Mediensammlung suchen" +
                PShortKeyFactory.SHORT_CUT_LEER + PShortcut.SHORTCUT_SEARCH_FILM_IN_MEDIACOLLECTION.getActShortcut());
        miFilmMediaCollection.setOnAction(a -> {
            progData.audioGuiController.searchFilmInMediaCollection();
        });
        mb.getItems().addAll(miFilmMediaCollection);


        //Blacklist
        Menu submenuBlacklist = new Menu("Blacklist");
        final MenuItem miBlack = new MenuItem("Blacklist-Eintrag für das Audio erstellen" +
                PShortKeyFactory.SHORT_CUT_LEER + PShortcut.SHORTCUT_ADD_BLACKLIST.getActShortcut());
        miBlack.setOnAction(event -> BlacklistFactory.addBlackFilm(BlacklistFactory.BLACK_SRC.AUDIO));

        final MenuItem miBlackChannelTheme = new MenuItem("Markierte Sender/Themen direkt in die Blacklist einfügen" +
                PShortKeyFactory.SHORT_CUT_LEER + PShortcut.SHORTCUT_ADD_BLACKLIST_CHANNEL_THEME.getActShortcut());
        miBlackChannelTheme.setOnAction(event -> {
            BlacklistFactory.addBlackChannelThemeFilm(BlacklistFactory.BLACK_SRC.AUDIO, true);
        });
        final MenuItem miBlackTheme = new MenuItem("Markierte Themen direkt in die Blacklist einfügen" +
                PShortKeyFactory.SHORT_CUT_LEER + PShortcut.SHORTCUT_ADD_BLACKLIST_THEME.getActShortcut());
        miBlackTheme.setOnAction(event -> {
            BlacklistFactory.addBlackChannelThemeFilm(BlacklistFactory.BLACK_SRC.AUDIO, false);
        });
        submenuBlacklist.getItems().addAll(miBlack, miBlackChannelTheme, miBlackTheme);
        mb.getItems().addAll(submenuBlacklist);


        // Bookmarks
        Menu submenuBookmark = new Menu("Bookmarks");
        final MenuItem miBookmarkAdd = new MenuItem("Neue Bookmarks anlegen");
        miBookmarkAdd.setOnAction(a -> BookmarkFactory.addBookmarkList(true, progData.audioGuiController.getSelList(true)));

        final MenuItem miBookmarkDel = new MenuItem("Bookmarks löschen");
        miBookmarkDel.setOnAction(a -> BookmarkFactory.removeBookmarkList(progData.audioGuiController.getSelList(true)));

        final MenuItem miBookmarkDelAll = new MenuItem("Alle angelegten Bookmarks löschen");
        miBookmarkDelAll.setOnAction(a -> {
            BookmarkFactory.deleteAll(progData.primaryStage, true, true);
        });

        submenuBookmark.getItems().addAll(miBookmarkAdd, miBookmarkDel, miBookmarkDelAll);
        mb.getItems().add(submenuBookmark);

        final CheckMenuItem miSmallFilter = new CheckMenuItem("Einfachen Filter anzeigen");
        miSmallFilter.selectedProperty().bindBidirectional(ProgConfig.AUDIOFILTER_SMALL_FILTER);

        final MenuItem miShowFilter = new MenuItem("Filter ein-/ausblenden" +
                PShortKeyFactory.SHORT_CUT_LEER + PShortcut.SHORTCUT_SHOW_FILTER.getActShortcut());
        miShowFilter.disableProperty().bind(ProgConfig.AUDIO__FILTER_IS_RIP);
        miShowFilter.setOnAction(a -> MTPlayerFactory.setFilter());

        final MenuItem miShowInfo = new MenuItem("Infos ein-/ausblenden" +
                PShortKeyFactory.SHORT_CUT_LEER + PShortcut.SHORTCUT_SHOW_INFOS.getActShortcut());

        miShowInfo.disableProperty().bind(ProgConfig.AUDIO__INFO_PANE_IS_RIP
                .and(ProgConfig.AUDIO__BUTTON_PANE_IS_RIP)
                .and(ProgConfig.AUDIO__MEDIA_PANE_IS_RIP));
        miShowInfo.setOnAction(a -> MTPlayerFactory.setInfos());

        mb.getItems().add(new SeparatorMenuItem());
        mb.getItems().addAll(miSmallFilter, miShowFilter, miShowInfo);
        vBox.getChildren().add(mb);
    }


    public static Menu copyInfos(ProgData progData) {
        final Menu subMenuURL = new Menu("Audio-Infos kopieren");

        final MenuItem miCopyTheme = new MenuItem("Thema");
        miCopyTheme.setOnAction(a -> {
            progData.audioGuiController.copyFilmThemeTitle(true);
        });

        final MenuItem miCopyName = new MenuItem("Titel");
        miCopyName.setOnAction(a -> {
            progData.audioGuiController.copyFilmThemeTitle(false);
        });

        final MenuItem miCopyWeb = new MenuItem("Website-URL");
        miCopyWeb.setOnAction(a -> {
            progData.audioGuiController.copyWebsite();
        });

        final MenuItem miCopyUrl = new MenuItem("URL");
        miCopyUrl.setOnAction(a -> {
            progData.audioGuiController.copyUrl(FilmData.RESOLUTION_NORMAL);
        });

        subMenuURL.getItems().addAll(miCopyTheme, miCopyName, miCopyWeb);
        subMenuURL.getItems().add(new SeparatorMenuItem());
        subMenuURL.getItems().addAll(miCopyUrl);

        return subMenuURL;
    }
}
