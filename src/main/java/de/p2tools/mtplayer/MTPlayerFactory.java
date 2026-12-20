/*
 * P2tools Copyright (C) 2023 W. Xaver W.Xaver[at]googlemail.com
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


package de.p2tools.mtplayer;

import de.p2tools.mtplayer.controller.config.ProgConfig;
import de.p2tools.mtplayer.controller.config.ProgData;
import de.p2tools.mtplayer.controller.config.ProgInfos;
import de.p2tools.mtplayer.controller.data.blackdata.BlacklistFactory;
import de.p2tools.mtplayer.controller.load.LoadFactory;
import de.p2tools.mtplayer.gui.configdialog.ConfigDialogController;
import de.p2tools.p2lib.dialogs.dialog.P2DialogExtra;
import de.p2tools.p2lib.guitools.P2Text;
import de.p2tools.p2lib.guitools.P2WindowIcon;
import de.p2tools.p2lib.guitools.grid.P2GridConstraints;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class MTPlayerFactory {

    private MTPlayerFactory() {
    }

    public static List<Node[]> getInfoList() {
        List<Node[]> list = new ArrayList<>();

        list.add(new Node[]{P2Text.getLblTextBold("Filmliste:"),
                P2Text.getLblTextBold(ProgInfos.getLocalFilmListFile())});
        list.add(new Node[]{P2Text.getLblTextBold("Einstellungen:"),
                P2Text.getLblTextBold(ProgInfos.getSettingsFile().toAbsolutePath().toString())});

        int blSize = ProgData.getInstance().blackList.size();
        int buSize = ProgData.getInstance().bookmarkList.size();
        int hSizhe = ProgData.getInstance().historyListJson.size();
        int mSize = ProgData.getInstance().mediaDataList.size();

        DecimalFormat df = new DecimalFormat("#,###");
        String bl = df.format(blSize);
        String bu = df.format(buSize);
        String h = df.format(hSizhe);
        String m = df.format(mSize);

        int row = 0;
        GridPane gridPane = new GridPane(15, 2);
        gridPane.getColumnConstraints().addAll(P2GridConstraints.getCcPrefSize(),
                P2GridConstraints.getCcPrefSizeRight());
        gridPane.getRowConstraints().addAll(P2GridConstraints.getRcPrefSizeTop());
        gridPane.add(new Label("Blacklist:"), 0, row);
        gridPane.add(new Label(bl), 1, row);
        gridPane.add(new Label("Bookmarks:"), 0, ++row);
        gridPane.add(new Label(bu), 1, row);
        gridPane.add(new Label("History:"), 0, ++row);
        gridPane.add(new Label(h), 1, row);
        gridPane.add(new Label("Medien:"), 0, ++row);
        gridPane.add(new Label(m), 1, row);

        VBox vBox = new VBox();
        vBox.setAlignment(Pos.TOP_LEFT);
        Label lbl = P2Text.getLblTextBold("Anzahl:");
        vBox.getChildren().add(lbl);
        list.add(new Node[]{});
        list.add(new Node[]{vBox, gridPane});
        return list;
    }

    public static String getOwnIconPath() {
        if (ProgConfig.SYSTEM_USE_OWN_PROGRAM_ICON.getValue()) {
            return ProgConfig.SYSTEM_PROGRAM_ICON_PATH.getValueSafe();
        } else {
            return "";
        }
    }

    public static void setProgramIcon() {
        if (ProgConfig.SYSTEM_USE_OWN_PROGRAM_ICON.getValue()) {
            P2WindowIcon.setStageIcon(ProgConfig.SYSTEM_PROGRAM_ICON_PATH.getValueSafe());
        } else {
            P2WindowIcon.setStageIcon("");
        }
    }

    public static void centerGui() {
        ProgData.getInstance().primaryStage.centerOnScreen();
    }

    public static void loadFilmlist() {
        LoadFactory.updateLists(true); // Filmliste/Audioliste aktualisieren, wenn notwendig
//        LoadFilmFactory.loadFilmListFromWeb(true);
    }

    public static void updateFilmlist() {
        LoadFactory.updateLists(false); // Filmliste/Audioliste aktualisieren, wenn notwendig
//        LoadFilmFactory.loadFilmListFromWeb(false);
    }

    public static void minimizeGui() {
        ProgData.getInstance().primaryStage.setIconified(true);
        P2DialogExtra.getDialogList().forEach(p2Dialog -> p2Dialog.getStage().setIconified(true));
    }

    public static void setFilter() {
        if (MTPlayerController.TAB_FILM_ON.get()) {
            ProgConfig.FILM__FILTER_IS_SHOWING.setValue(!ProgConfig.FILM__FILTER_IS_SHOWING.getValue());
        } else if (MTPlayerController.TAB_AUDIO_ON.get()) {
            ProgConfig.AUDIO__FILTER_IS_SHOWING.setValue(!ProgConfig.AUDIO__FILTER_IS_SHOWING.getValue());
        } else if (MTPlayerController.TAB_LIVE_ON.get()) {
            ProgConfig.LIVE_FILM__FILTER_IS_SHOWING.setValue(!ProgConfig.LIVE_FILM__FILTER_IS_SHOWING.getValue());
        } else if (MTPlayerController.TAB_DOWNLOAD_ON.get()) {
            ProgConfig.DOWNLOAD__FILTER_IS_SHOWING.setValue(!ProgConfig.DOWNLOAD__FILTER_IS_SHOWING.getValue());
        } else if (MTPlayerController.TAB_ABO_ON.get()) {
            ProgConfig.ABO__FILTER_IS_SHOWING.setValue(!ProgConfig.ABO__FILTER_IS_SHOWING.getValue());
        }
    }

    public static void setInfos() {
        if (MTPlayerController.TAB_FILM_ON.get()) {
            ProgConfig.FILM__INFO_IS_SHOWING.setValue(!ProgConfig.FILM__INFO_IS_SHOWING.getValue());
        } else if (MTPlayerController.TAB_AUDIO_ON.get()) {
            ProgConfig.AUDIO__INFO_IS_SHOWING.setValue(!ProgConfig.AUDIO__INFO_IS_SHOWING.getValue());
        } else if (MTPlayerController.TAB_LIVE_ON.get()) {
            ProgConfig.LIVE_FILM__INFO_IS_SHOWING.setValue(!ProgConfig.LIVE_FILM__INFO_IS_SHOWING.getValue());
        } else if (MTPlayerController.TAB_DOWNLOAD_ON.get()) {
            ProgConfig.DOWNLOAD__INFO_IS_SHOWING.setValue(!ProgConfig.DOWNLOAD__INFO_IS_SHOWING.getValue());
        } else if (MTPlayerController.TAB_ABO_ON.get()) {
            ProgConfig.ABO__INFO_IS_SHOWING.setValue(!ProgConfig.ABO__INFO_IS_SHOWING.getValue());
        }
    }

    public static void showFilmInfos() {
        if (MTPlayerController.TAB_FILM_ON.get()) {
            ProgData.getInstance().filmGuiController.showFilmInfo();
        } else if (MTPlayerController.TAB_AUDIO_ON.get()) {
            ProgData.getInstance().audioGuiController.showFilmInfo();
        } else if (MTPlayerController.TAB_LIVE_ON.get()) {
            ProgData.getInstance().liveFilmGuiController.showFilmInfo();
        } else if (MTPlayerController.TAB_DOWNLOAD_ON.get()) {
            ProgData.getInstance().downloadGuiController.showFilmInfo();
        }
    }

    public static void copyTheme() {
        if (MTPlayerController.TAB_FILM_ON.get()) {
            ProgData.getInstance().filmGuiController.copyFilmThemeTitle(true);
        } else if (MTPlayerController.TAB_AUDIO_ON.get()) {
            ProgData.getInstance().audioGuiController.copyFilmThemeTitle(true);
        } else if (MTPlayerController.TAB_LIVE_ON.get()) {
            ProgData.getInstance().liveFilmGuiController.copyFilmThemeTitle(true);
        } else if (MTPlayerController.TAB_DOWNLOAD_ON.get()) {
            ProgData.getInstance().downloadGuiController.copyFilmThemeTitle(true);
        }
    }

    public static void copyTitle() {
        if (MTPlayerController.TAB_FILM_ON.get()) {
            ProgData.getInstance().filmGuiController.copyFilmThemeTitle(false);
        } else if (MTPlayerController.TAB_AUDIO_ON.get()) {
            ProgData.getInstance().audioGuiController.copyFilmThemeTitle(false);
        } else if (MTPlayerController.TAB_LIVE_ON.get()) {
            ProgData.getInstance().liveFilmGuiController.copyFilmThemeTitle(false);
        } else if (MTPlayerController.TAB_DOWNLOAD_ON.get()) {
            ProgData.getInstance().downloadGuiController.copyFilmThemeTitle(false);
        }
    }

    public static void addBlacklist() {
        if (MTPlayerController.TAB_FILM_ON.get()) {
            BlacklistFactory.addBlackFilm(BlacklistFactory.BLACK_SRC.FILM);
        } else if (MTPlayerController.TAB_AUDIO_ON.get()) {
            BlacklistFactory.addBlackFilm(BlacklistFactory.BLACK_SRC.AUDIO);
        } else if (MTPlayerController.TAB_DOWNLOAD_ON.get()) {
            BlacklistFactory.addBlackFilm(BlacklistFactory.BLACK_SRC.DOWNLOAD);
        }
    }

    public static void addBlacklistTheme() {
        if (MTPlayerController.TAB_FILM_ON.get()) {
            BlacklistFactory.addBlackChannelThemeFilm(BlacklistFactory.BLACK_SRC.FILM, false);
        } else if (MTPlayerController.TAB_AUDIO_ON.get()) {
            BlacklistFactory.addBlackChannelThemeFilm(BlacklistFactory.BLACK_SRC.AUDIO, false);
        } else if (MTPlayerController.TAB_DOWNLOAD_ON.get()) {
            BlacklistFactory.addBlackChannelThemeTitleDownload(false, false);
        }
    }

    public static void addBlacklistChannelTheme() {
        if (MTPlayerController.TAB_FILM_ON.get()) {
            BlacklistFactory.addBlackChannelThemeFilm(BlacklistFactory.BLACK_SRC.FILM, true);
        } else if (MTPlayerController.TAB_AUDIO_ON.get()) {
            BlacklistFactory.addBlackChannelThemeFilm(BlacklistFactory.BLACK_SRC.AUDIO, true);
        } else if (MTPlayerController.TAB_DOWNLOAD_ON.get()) {
            BlacklistFactory.addBlackChannelThemeTitleDownload(true, false);
        }
    }

    public static void showBlacklist() {
        new ConfigDialogController(ProgData.getInstance(), true);
    }

    public static void setMediaCollection() {
        if (MTPlayerController.TAB_FILM_ON.get()) {
            ProgData.getInstance().filmGuiController.searchFilmInMediaCollection();
        } else if (MTPlayerController.TAB_AUDIO_ON.get()) {
            ProgData.getInstance().audioGuiController.searchFilmInMediaCollection();
        } else if (MTPlayerController.TAB_LIVE_ON.get()) {
            ProgData.getInstance().liveFilmGuiController.searchFilmInMediaCollection();
        } else if (MTPlayerController.TAB_DOWNLOAD_ON.get()) {
            ProgData.getInstance().downloadGuiController.searchFilmInMediaCollection();
        }
    }

    public static void undoDels() {
        if (MTPlayerController.TAB_DOWNLOAD_ON.get()) {
            ProgData.getInstance().downloadList.undoDownloads();
        } else if (MTPlayerController.TAB_ABO_ON.get()) {
            ProgData.getInstance().aboList.undoAbos();
        }
    }
}
