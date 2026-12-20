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
import de.p2tools.mtplayer.controller.worker.ThemeListFactory;
import de.p2tools.mtplayer.gui.filter.helper.PCboString;
import de.p2tools.mtplayer.gui.tools.HelpText;
import de.p2tools.p2lib.P2LibConst;
import de.p2tools.p2lib.guitools.P2ButtonClearFilterFactory;
import de.p2tools.p2lib.guitools.P2GuiTools;
import de.p2tools.p2lib.guitools.pcbo.P2CboCheckBoxListString;
import de.p2tools.p2lib.ikonli.P2IconFactory;
import de.p2tools.p2lib.mediathek.filter.FilterCheck;
import de.p2tools.p2lib.mediathek.filter.FilterCheckRegEx;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class AboFilterController extends FilterController {

    public static final int LAST_ABO_MIN = 0;
    public static final int LAST_ABO_MAX = 300;

    private P2CboCheckBoxListString mbChannel;
    //    private final ComboBox<String> cboState = new ComboBox<>(); // Abo ein-/ausgeschaltet
    private PCboString cboName;
    private PCboString cboSearchText;
    private PCboString cboDescription;
    private final Slider slider = new Slider();
    private final Label lblTimeRangeValue = new Label();
    private final CheckBox chkOld = new CheckBox("Nur markieren");
    private final CheckBox chkNoFilm = new CheckBox("Keine Filme in der Filmliste");
    private final RadioButton rbAll = new RadioButton("Alle");
    private final RadioButton rbFilm = new RadioButton("Filme");
    private final RadioButton rbAudio = new RadioButton("Audios");
    private final RadioButton rbStateAll = new RadioButton("Alle");
    private final RadioButton rbStateOn = new RadioButton("Ein");
    private final RadioButton rbStateOff = new RadioButton("Aus");


    private final ProgData progData;

    public AboFilterController() {
        VBox vBoxFilter = getVBoxFilter();
        this.progData = ProgData.getInstance();
        progData.aboFilterController = this;

        ToggleGroup tg = new ToggleGroup();
        rbAll.setToggleGroup(tg);
        rbFilm.setToggleGroup(tg);
        rbAudio.setToggleGroup(tg);

        ToggleGroup tgActive = new ToggleGroup();
        rbStateAll.setToggleGroup(tgActive);
        rbStateOn.setToggleGroup(tgActive);
        rbStateOff.setToggleGroup(tgActive);

        initLastAboFilter();
        initFilter();

        addCont("Abos für Sender", mbChannel, vBoxFilter);
//        addCont("Status", cboState, vBoxFilter);
        addCont("Name", cboName, vBoxFilter);
        addCont("Filtertext", cboSearchText, vBoxFilter);
        addCont("Beschreibung", cboDescription, vBoxFilter);

        // State
        vBoxFilter.getChildren().add(P2GuiTools.getDistanceV(5));
        VBox vBoxState = new VBox(2);
        Label lblState = new Label("Status");
        HBox hBoxState = new HBox(P2LibConst.SPACING_HBOX);
        hBoxState.getChildren().addAll(rbStateAll, rbStateOn, rbStateOff);
        vBoxState.getChildren().addAll(lblState, hBoxState);
        vBoxFilter.getChildren().addAll(vBoxState);

        // Filme/Audios
        vBoxFilter.getChildren().add(P2GuiTools.getDistanceV(5));
        VBox vBoxRadio = new VBox(2);
        Label lblRadio = new Label("Abos für Liste");
        HBox hBoxRadio = new HBox(P2LibConst.SPACING_HBOX);
        hBoxRadio.getChildren().addAll(rbAll, rbFilm, rbAudio);
        vBoxRadio.getChildren().addAll(lblRadio, hBoxRadio);
        vBoxFilter.getChildren().addAll(vBoxRadio);

        // Last NoFilm
        vBoxFilter.getChildren().add(P2GuiTools.getDistanceV(10));
        vBoxFilter.getChildren().addAll(chkNoFilm);

        // Last Abo
        vBoxFilter.getChildren().add(P2GuiTools.getDistanceV(10));
        VBox vBox = new VBox();
        HBox h = new HBox();
        Label lblTimeRange = new Label("Kein Abo seit:");
        h.getChildren().addAll(lblTimeRange, P2GuiTools.getHBoxGrower(), lblTimeRangeValue);
        vBox.getChildren().addAll(h, slider, chkOld);
        vBoxFilter.getChildren().addAll(vBox);

        // Sortierung
        vBoxFilter.getChildren().add(P2GuiTools.getDistanceV(10));
        FilterControllerSort filterControllerSort = new FilterControllerSort(FilterControllerSort.SORTER.ABO);
        vBoxFilter.getChildren().addAll(/*P2GuiTools.getDistanceV(10),*/ filterControllerSort);
        filterControllerSort.visibleProperty().bind(ProgConfig.SYSTEM_SORT_ABO_TABLE);
        filterControllerSort.managedProperty().bind(filterControllerSort.visibleProperty());

        final Button btnHelpFilter = P2IconFactory.getHelpButton("Filter", HelpText.GUI_ABO_FILTER);
        Button btnClear = P2ButtonClearFilterFactory.getPButtonClearFilter();

        vBoxFilter.getChildren().add(P2GuiTools.getDistanceV(20));
        HBox hBox = new HBox(P2LibConst.SPACING_HBOX);
        hBox.setAlignment(Pos.CENTER);
        hBox.getChildren().addAll(btnHelpFilter, P2GuiTools.getHBoxGrower(), btnClear);

        vBoxFilter.getChildren().addAll(P2GuiTools.getVBoxGrower(), hBox, P2GuiTools.getDistanceV(10));
        btnClear.setOnAction(a -> clearFilter());
    }

    private void initLastAboFilter() {
        slider.setMin(LAST_ABO_MIN);
        slider.setMax(LAST_ABO_MAX);
        slider.setShowTickLabels(true);

        slider.setMajorTickUnit(50);
        slider.setMinorTickCount(49);
        slider.setBlockIncrement(10);
        slider.setSnapToTicks(true);

        slider.setLabelFormatter(new StringConverter<>() {
            @Override
            public String toString(Double x) {
                if (x == FilterCheck.FILTER_ALL_OR_MIN) return "alles";

                return x.intValue() + "";
            }

            @Override
            public Double fromString(String string) {
                return null;
            }
        });

        slider.setValue(ProgConfig.FILTER_ABO_LAST_ABO.get());
        setLabelSlider();
        // kein direktes binding wegen: valueChangingProperty, nur melden wenn "steht"
        slider.valueProperty().addListener((o, oldV, newV) -> {
            setLabelSlider();
            if (!slider.isValueChanging()) {
                ProgConfig.FILTER_ABO_LAST_ABO.set((int) slider.getValue());
            }
        });
        slider.valueChangingProperty().addListener((observable, oldvalue, newvalue) -> {
                    if (!newvalue) {
                        ProgConfig.FILTER_ABO_LAST_ABO.set((int) slider.getValue());
                    }
                }
        );
    }

    private void setLabelSlider() {
        final String txtAll = "Alles";

        int i = (int) slider.getValue();
        String tNr = i + "";

        if (i == LAST_ABO_MIN) {
            lblTimeRangeValue.setText(txtAll);
        } else {
            lblTimeRangeValue.setText(tNr + (i == 1 ? " Tag" : " Tagen"));
        }
    }

    private void initFilter() {
        rbAll.selectedProperty().addListener((u, o, n) -> {
            if (rbAll.isSelected())
                ProgConfig.FILTER_ABO_LIST.set(ProgConst.LIST_ALL);
        });
        rbFilm.selectedProperty().addListener((u, o, n) -> {
            if (rbFilm.isSelected())
                ProgConfig.FILTER_ABO_LIST.set(ProgConst.LIST_FILM);
        });
        rbAudio.selectedProperty().addListener((u, o, n) -> {
            if (rbAudio.isSelected())
                ProgConfig.FILTER_ABO_LIST.set(ProgConst.LIST_AUDIO);
        });
        ProgConfig.FILTER_ABO_LIST.addListener((u, o, n) -> {
            rbAll.setSelected(ProgConfig.FILTER_ABO_LIST.get() == ProgConst.LIST_ALL);
            rbFilm.setSelected(ProgConfig.FILTER_ABO_LIST.get() == ProgConst.LIST_FILM);
            rbAudio.setSelected(ProgConfig.FILTER_ABO_LIST.get() == ProgConst.LIST_AUDIO);
        });

        rbAll.setSelected(ProgConfig.FILTER_ABO_LIST.get() == ProgConst.LIST_ALL);
        rbFilm.setSelected(ProgConfig.FILTER_ABO_LIST.get() == ProgConst.LIST_FILM);
        rbAudio.setSelected(ProgConfig.FILTER_ABO_LIST.get() == ProgConst.LIST_AUDIO);


        rbStateAll.selectedProperty().addListener((u, o, n) -> {
            if (rbStateAll.isSelected())
                ProgConfig.FILTER_ABO_STATE.set(ProgConst.STATE_ALL);
        });
        rbStateOn.selectedProperty().addListener((u, o, n) -> {
            if (rbStateOn.isSelected())
                ProgConfig.FILTER_ABO_STATE.set(ProgConst.STATE_ON);
        });
        rbStateOff.selectedProperty().addListener((u, o, n) -> {
            if (rbStateOff.isSelected())
                ProgConfig.FILTER_ABO_STATE.set(ProgConst.STATE_OFF);
        });
        ProgConfig.FILTER_ABO_STATE.addListener((u, o, n) -> {
            rbStateAll.setSelected(ProgConfig.FILTER_ABO_STATE.get() == ProgConst.STATE_ALL);
            rbStateOn.setSelected(ProgConfig.FILTER_ABO_STATE.get() == ProgConst.STATE_ON);
            rbStateOff.setSelected(ProgConfig.FILTER_ABO_STATE.get() == ProgConst.STATE_OFF);
        });

        rbStateAll.setSelected(ProgConfig.FILTER_ABO_STATE.get() == ProgConst.STATE_ALL);
        rbStateOn.setSelected(ProgConfig.FILTER_ABO_STATE.get() == ProgConst.STATE_ON);
        rbStateOff.setSelected(ProgConfig.FILTER_ABO_STATE.get() == ProgConst.STATE_OFF);


        mbChannel = new P2CboCheckBoxListString(ProgConfig.FILTER_ABO_CHANNEL,
                ThemeListFactory.channelsForAbosList);

//        cboState.getItems().addAll(AboConstants.ALL, AboConstants.ABO_ON, AboConstants.ABO_OFF);
//        cboState.valueProperty().bindBidirectional(ProgConfig.FILTER_ABO_TYPE);

        cboName = new PCboString(progData.stringFilterLists.getFilterListAboName(),
                ProgConfig.FILTER_ABO_NAME);
        new FilterCheckRegEx(cboName.getEditor());

        cboSearchText = new PCboString(progData.stringFilterLists.getFilterListAboSearchText(),
                ProgConfig.FILTER_ABO_SEARCH_TEXT);
        new FilterCheckRegEx(cboSearchText.getEditor());

        cboDescription = new PCboString(progData.stringFilterLists.getFilterListAboDescription(),
                ProgConfig.FILTER_ABO_DESCRIPTION);
        new FilterCheckRegEx(cboDescription.getEditor());

        slider.valueProperty().bindBidirectional(ProgConfig.FILTER_ABO_LAST_ABO);
        chkOld.selectedProperty().bindBidirectional(ProgConfig.FILTER_ABO_ONLY_MARK);

        chkNoFilm.selectedProperty().bindBidirectional(ProgConfig.FILTER_ABO_NO_FILM);
    }

    private void clearFilter() {
        ProgConfig.FILTER_ABO_NAME.set("");
        ProgConfig.FILTER_ABO_SEARCH_TEXT.set("");
        ProgConfig.FILTER_ABO_DESCRIPTION.set("");
        ProgConfig.FILTER_ABO_CHANNEL.setValue("");
        ProgConfig.FILTER_ABO_TYPE.set("");
        ProgConfig.FILTER_ABO_LIST.set(ProgConst.LIST_ALL);
        ProgConfig.FILTER_ABO_STATE.set(ProgConst.STATE_ALL);
        ProgConfig.FILTER_ABO_LAST_ABO.set(LAST_ABO_MIN);
        ProgConfig.FILTER_ABO_ONLY_MARK.set(false);
        ProgConfig.FILTER_ABO_NO_FILM.set(false);
    }
}
