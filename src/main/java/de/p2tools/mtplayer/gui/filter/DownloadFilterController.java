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

package de.p2tools.mtplayer.gui.filter;

import de.p2tools.mtplayer.controller.config.ProgConfig;
import de.p2tools.mtplayer.controller.config.ProgConst;
import de.p2tools.mtplayer.controller.config.ProgData;
import de.p2tools.mtplayer.controller.data.download.DownloadConstants;
import de.p2tools.mtplayer.controller.data.download.DownloadInfosFactory;
import de.p2tools.mtplayer.controller.worker.ThemeListFactory;
import de.p2tools.mtplayer.gui.filter.helper.PCboString;
import de.p2tools.mtplayer.gui.tools.HelpText;
import de.p2tools.p2lib.P2LibConst;
import de.p2tools.p2lib.guitools.P2ButtonClearFilterFactory;
import de.p2tools.p2lib.guitools.P2GuiTools;
import de.p2tools.p2lib.guitools.pcbo.P2CboCheckBoxListString;
import de.p2tools.p2lib.ikonli.P2IconFactory;
import javafx.beans.binding.Bindings;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class DownloadFilterController extends FilterController {

    //    private final ComboBox<String> cboList = new ComboBox<>(); //Downloadquelle: Filme/Audios
    private final ComboBox<String> cboSrc = new ComboBox<>(); //Downloadquelle: Abo, manuell gestartet
    //    private final ComboBox<String> cboKind = new ComboBox<>(); //Download über Programm / direkter Downlaod, http
    private final P2CboCheckBoxListString mbChannel;
    private final ComboBox<String> cboAbo = new ComboBox<>();
    private final ComboBox<String> cboState = new ComboBox<>();
    private final PCboString cboThemeTitle;

    private final RadioButton rbAll = new RadioButton("Alle");
    private final RadioButton rbFilm = new RadioButton("Filme");
    private final RadioButton rbAudio = new RadioButton("Audios");
    private final RadioButton rbTypeAll = new RadioButton("Alle");
    private final RadioButton rbTypeDirect = new RadioButton("Direkt");
    private final RadioButton rbTypeProgram = new RadioButton("Programm");

    private final Spinner<Integer> spinnerAnz = new Spinner<>(1, 9, 1);
    private final Slider sliderBandwidth = new Slider();
    private final Button btnClear = P2ButtonClearFilterFactory.getPButtonClearFilter();
    private final Label lblBandwidth = new Label();
    private final FilterControllerSort filterControllerSort;

    private final VBox vBoxFilter;
    private final ProgData progData;

    public DownloadFilterController() {
        this.progData = ProgData.getInstance();
        vBoxFilter = getVBoxFilter();
        ProgData progData = ProgData.getInstance();
        progData.downloadFilterController = this;

        mbChannel = new P2CboCheckBoxListString(ProgConfig.FILTER_DOWNLOAD_CHANNEL,
                ThemeListFactory.allChannelListFilm);

        this.cboThemeTitle = new PCboString(progData.stringFilterLists.getFilterListDownloadThemeTitle(),
                ProgConfig.FILTER_DOWNLOAD_THEME_TITLE, () -> false);
        filterControllerSort = new FilterControllerSort(FilterControllerSort.SORTER.DOWNLOAD);

        initLayout();
        initFilter();

        initNumberDownloads();
        DownloadInfosFactory.initBandwidth(sliderBandwidth, lblBandwidth);
    }

    private void initLayout() {
        ToggleGroup tg = new ToggleGroup();
        rbAll.setToggleGroup(tg);
        rbFilm.setToggleGroup(tg);
        rbAudio.setToggleGroup(tg);

        addCont("Sender", mbChannel, vBoxFilter);
        addCont("Thema/Titel", cboThemeTitle, vBoxFilter);

        addCont("Abo", cboAbo, vBoxFilter);
//        addCont("Liste", cboList, vBoxFilter);
//        addCont("Downloadart", cboKind, vBoxFilter);
        addCont("Status", cboState, vBoxFilter);

        vBoxFilter.getChildren().add(P2GuiTools.getDistanceV(10));
        VBox vBoxType = new VBox(2);
        HBox hBoxType = new HBox(P2LibConst.SPACING_HBOX);
        hBoxType.getChildren().addAll(rbTypeAll, rbTypeDirect, rbTypeProgram);
        vBoxType.getChildren().addAll(new Label("Downloadart"), hBoxType);
        vBoxFilter.getChildren().add(vBoxType);

        vBoxFilter.getChildren().add(P2GuiTools.getDistanceV(10));
        VBox vBoxRadio = new VBox(2);
        HBox hBoxRadio = new HBox(P2LibConst.SPACING_HBOX);
        hBoxRadio.getChildren().addAll(rbAll, rbFilm, rbAudio);
        vBoxRadio.getChildren().addAll(new Label("Downloads für Liste"), hBoxRadio);
        vBoxFilter.getChildren().add(vBoxRadio);

        // Sortierung
        vBoxFilter.getChildren().add(P2GuiTools.getDistanceV(10));
        vBoxFilter.getChildren().addAll(filterControllerSort);
        filterControllerSort.visibleProperty().bind(ProgConfig.SYSTEM_SORT_DOWNLOAD_TABLE);
        filterControllerSort.managedProperty().bind(filterControllerSort.visibleProperty());

        final Button btnHelpFilter = P2IconFactory.getHelpButton("Filter", HelpText.GUI_DOWNLOAD_FILTER);
        vBoxFilter.getChildren().addAll(P2GuiTools.getDistanceV(20));
        HBox hBox = new HBox(P2LibConst.SPACING_HBOX);
        hBox.setAlignment(Pos.CENTER);
        hBox.getChildren().addAll(btnHelpFilter, P2GuiTools.getHBoxGrower(), btnClear);

        vBoxFilter.getChildren().addAll(P2GuiTools.getVBoxGrower(), hBox, P2GuiTools.getDistanceV(10));

        // black
        VBox vb = new VBox(FilterController.FILTER_SPACING_TEXTFILTER);
        addCont("Gleichzeitige Downloads", spinnerAnz, vb);

        Label lblText = new Label("Max. Bandbreite: ");
        lblText.setMinWidth(0);
        lblText.setTooltip(new Tooltip("Maximale Bandbreite die ein einzelner Download beanspruchen darf \n" +
                "oder unbegrenzt wenn \"aus\""));
        sliderBandwidth.setTooltip(new Tooltip("Maximale Bandbreite die ein einzelner Download beanspruchen darf \n" +
                "oder unbegrenzt wenn \"aus\""));

        HBox h = new HBox();
        h.getChildren().addAll(lblText, P2GuiTools.getHBoxGrower(), lblBandwidth);
        addCont(h, sliderBandwidth, vb);

        getVBoxBlack().getChildren().add(vb);
    }

    private void initFilter() {
        btnClear.setOnAction(a -> clearFilter());

//        cboList.getItems().addAll(DownloadConstants.ALL,
//                DownloadConstants.SRC_COMBO_FILM,
//                DownloadConstants.SRC_COMBO_AUDIO);
//        cboList.valueProperty().bindBidirectional(ProgConfig.FILTER_DOWNLOAD_LIST);

        cboSrc.getItems().addAll(DownloadConstants.ALL,
                DownloadConstants.SRC_COMBO_DOWNLOAD,
                DownloadConstants.SRC_COMBO_ABO);
        Bindings.bindBidirectional(cboSrc.valueProperty(), ProgConfig.FILTER_DOWNLOAD_SOURCE,
                new StringConverter<>() {
                    @Override
                    public String fromString(String cb) {
                        switch (cb) {
                            case DownloadConstants.ALL:
                                return DownloadConstants.ALL;
                            case DownloadConstants.SRC_COMBO_ABO:
                                return DownloadConstants.SRC_ABO;
                            case DownloadConstants.SRC_COMBO_DOWNLOAD:
                                return DownloadConstants.SRC_DOWNLOAD;
                            default:
                                return DownloadConstants.ALL;
                        }
                    }

                    @Override
                    public String toString(String prop) {
                        switch (prop) {
                            case DownloadConstants.ALL:
                                return DownloadConstants.ALL;
                            case DownloadConstants.SRC_ABO:
                                return DownloadConstants.SRC_COMBO_ABO;
                            case DownloadConstants.SRC_DOWNLOAD:
                                return DownloadConstants.SRC_COMBO_DOWNLOAD;
                            default:
                                return DownloadConstants.ALL;
                        }
                    }
                });

//        cboKind.getItems().addAll(DownloadConstants.ALL,
//                DownloadConstants.TYPE_COMBO_DOWNLOAD,
//                DownloadConstants.TYPE_COMBO_PROGRAM);
//        Bindings.bindBidirectional(cboKind.valueProperty(), ProgConfig.FILTER_DOWNLOAD_TYPE,
//                new StringConverter<>() {
//
//                    @Override
//                    public String fromString(String cb) {
//                        switch (cb) {
//                            case DownloadConstants.ALL:
//                                return DownloadConstants.ALL;
//                            case DownloadConstants.TYPE_COMBO_DOWNLOAD:
//                                return DownloadConstants.TYPE_DOWNLOAD;
//                            case DownloadConstants.TYPE_COMBO_PROGRAM:
//                                return DownloadConstants.TYPE_PROGRAM;
//                            default:
//                                return DownloadConstants.ALL;
//                        }
//                    }
//
//                    @Override
//                    public String toString(String prop) {
//                        switch (prop) {
//                            case DownloadConstants.ALL:
//                                return DownloadConstants.ALL;
//                            case DownloadConstants.TYPE_DOWNLOAD:
//                                return DownloadConstants.TYPE_COMBO_DOWNLOAD;
//                            case DownloadConstants.TYPE_PROGRAM:
//                                return DownloadConstants.TYPE_COMBO_PROGRAM;
//                            default:
//                                return DownloadConstants.ALL;
//                        }
//                    }
//                });

        cboState.getItems().addAll(DownloadConstants.ALL,
                DownloadConstants.STATE_COMBO_NOT_STARTED,
                DownloadConstants.STATE_COMBO_WAITING,
                DownloadConstants.STATE_COMBO_STARTED,
                DownloadConstants.STATE_COMBO_LOADING,
                DownloadConstants.STATE_COMBO_ERROR);
        cboState.valueProperty().bindBidirectional(ProgConfig.FILTER_DOWNLOAD_STATE);

        cboAbo.setItems(ThemeListFactory.allAboNamesList);
        cboAbo.valueProperty().bindBidirectional(ProgConfig.FILTER_DOWNLOAD_ABO);

        // Liste
        rbAll.selectedProperty().addListener((u, o, n) -> {
            if (rbAll.isSelected())
                ProgConfig.FILTER_DOWNLOAD_LIST.set(ProgConst.LIST_ALL);
        });
        rbFilm.selectedProperty().addListener((u, o, n) -> {
            if (rbFilm.isSelected())
                ProgConfig.FILTER_DOWNLOAD_LIST.set(ProgConst.LIST_FILM);
        });
        rbAudio.selectedProperty().addListener((u, o, n) -> {
            if (rbAudio.isSelected())
                ProgConfig.FILTER_DOWNLOAD_LIST.set(ProgConst.LIST_AUDIO);
        });
        ProgConfig.FILTER_DOWNLOAD_LIST.addListener((u, o, n) -> {
            rbAll.setSelected(ProgConfig.FILTER_DOWNLOAD_LIST.get() == ProgConst.LIST_ALL);
            rbFilm.setSelected(ProgConfig.FILTER_DOWNLOAD_LIST.get() == ProgConst.LIST_FILM);
            rbAudio.setSelected(ProgConfig.FILTER_DOWNLOAD_LIST.get() == ProgConst.LIST_AUDIO);
        });

        // Art
        rbAll.setSelected(ProgConfig.FILTER_DOWNLOAD_TYPE.get() == ProgConst.LIST_ALL);
        rbFilm.setSelected(ProgConfig.FILTER_DOWNLOAD_LIST.get() == ProgConst.LIST_FILM);
        rbAudio.setSelected(ProgConfig.FILTER_DOWNLOAD_LIST.get() == ProgConst.LIST_AUDIO);

        rbTypeAll.selectedProperty().addListener((u, o, n) -> {
            if (rbTypeAll.isSelected())
                ProgConfig.FILTER_DOWNLOAD_TYPE.set(ProgConst.TYPE_ALL);
        });
        rbTypeDirect.selectedProperty().addListener((u, o, n) -> {
            if (rbTypeDirect.isSelected())
                ProgConfig.FILTER_DOWNLOAD_TYPE.set(ProgConst.TYPE_DIRECT);
        });
        rbTypeProgram.selectedProperty().addListener((u, o, n) -> {
            if (rbTypeProgram.isSelected())
                ProgConfig.FILTER_DOWNLOAD_TYPE.set(ProgConst.TYPE_PROGRAM);
        });
        ProgConfig.FILTER_DOWNLOAD_TYPE.addListener((u, o, n) -> {
            rbTypeAll.setSelected(ProgConfig.FILTER_DOWNLOAD_TYPE.get() == ProgConst.TYPE_ALL);
            rbTypeDirect.setSelected(ProgConfig.FILTER_DOWNLOAD_TYPE.get() == ProgConst.TYPE_DIRECT);
            rbTypeProgram.setSelected(ProgConfig.FILTER_DOWNLOAD_TYPE.get() == ProgConst.TYPE_PROGRAM);
        });

        rbTypeAll.setSelected(ProgConfig.FILTER_DOWNLOAD_TYPE.get() == ProgConst.TYPE_ALL);
        rbTypeDirect.setSelected(ProgConfig.FILTER_DOWNLOAD_TYPE.get() == ProgConst.TYPE_DIRECT);
        rbTypeProgram.setSelected(ProgConfig.FILTER_DOWNLOAD_TYPE.get() == ProgConst.TYPE_PROGRAM);
    }

    private void initNumberDownloads() {
        spinnerAnz.valueProperty().addListener((u, o, n) -> {
            ProgConfig.DOWNLOAD_MAX_DOWNLOADS.setValue(spinnerAnz.getValue());
        });
        ProgConfig.DOWNLOAD_MAX_DOWNLOADS.addListener((u, o, n) -> {
            spinnerAnz.getValueFactory().setValue(ProgConfig.DOWNLOAD_MAX_DOWNLOADS.getValue());
        });
        spinnerAnz.getValueFactory().setValue(ProgConfig.DOWNLOAD_MAX_DOWNLOADS.getValue());
    }

    private void clearFilter() {
//        if (cboList.getSelectionModel() != null) {
//            cboList.getSelectionModel().selectFirst();
//        }
        if (cboSrc.getSelectionModel() != null) {
            cboSrc.getSelectionModel().selectFirst();
        }
//        if (cboKind.getSelectionModel() != null) {
//            cboKind.getSelectionModel().selectFirst();
//        }

        ProgConfig.FILTER_DOWNLOAD_CHANNEL.setValue("");
        if (cboAbo.getSelectionModel() != null) {
            cboAbo.getSelectionModel().selectFirst();
        }
        if (cboState.getSelectionModel() != null) {
            cboState.getSelectionModel().selectFirst();
        }
        if (cboThemeTitle.getSelectionModel() != null) {
            cboThemeTitle.getSelectionModel().selectFirst();
        }
        ProgConfig.FILTER_DOWNLOAD_LIST.set(ProgConst.LIST_ALL);
        ProgConfig.FILTER_DOWNLOAD_TYPE.set(ProgConst.TYPE_ALL);
    }
}
