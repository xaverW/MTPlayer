package de.p2tools.mtplayer.gui.filter.live;

import de.p2tools.mtplayer.controller.config.ProgConfig;
import de.p2tools.mtplayer.controller.config.ProgData;
import de.p2tools.mtplayer.controller.livesearch.LiveSearchAudio;
import de.p2tools.mtplayer.controller.livesearch.audio.AudioDto;
import de.p2tools.mtplayer.controller.livesearch.tools.LiveConst;
import de.p2tools.mtplayer.controller.livesearch.tools.LiveFactory;
import de.p2tools.mtplayer.gui.filter.helper.PCboString;
import de.p2tools.p2lib.P2LibConst;
import de.p2tools.p2lib.guitools.P2GuiTools;
import de.p2tools.p2lib.ikonli.P2IconFactory;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class LiveFilterTabAudio extends Tab {

    private final ProgData progData;
    private final AudioDto audioDto = new AudioDto();
    private final Label lblCount = new Label();
    private final VBox vBoxTab = new VBox();

    public LiveFilterTabAudio() {
        super("Audio");
        this.progData = ProgData.getInstance();
        this.setClosable(false);
        this.setContent(vBoxTab);

        ProgConfig.LIVE_FILM_GUI_SEARCH_AUDIO.addListener((u, o, n) ->
                audioDto.init()); // damit "weiter" nicht mehr geht
        addTabAudio();
        addProgress();
    }

    private void addTabAudio() {
        vBoxTab.setSpacing(P2LibConst.SPACING_VBOX);
        vBoxTab.setPadding(new Insets(P2LibConst.PADDING));
        vBoxTab.setAlignment(Pos.TOP_CENTER);

        Button btnSearch = new Button();
        btnSearch.setGraphic(P2IconFactory.P2ICON.BTN_SEARCH_S.getFontIcon());
        btnSearch.getStyleClass().add("buttonLow");
        btnSearch.setTooltip(new Tooltip("Suche starten"));
        btnSearch.setOnAction(a -> searchAudio());
        btnSearch.disableProperty().bind((ProgConfig.LIVE_FILM_GUI_SEARCH_AUDIO.length().lessThan(LiveConst.MIN_SEARCH_LENGTH))
                .or(LiveFactory.getProgressProperty(LiveFactory.CHANNEL.AUDIO).isNotEqualTo(LiveFactory.PROGRESS_NULL)));

        final PCboString cboSearch;
        cboSearch = new PCboString(progData.stringFilterLists.getFilterListLiveAudio(),
                ProgConfig.LIVE_FILM_GUI_SEARCH_AUDIO);
        VBox vBox = new VBox();
        vBox.setSpacing(2);
        HBox hBox = new HBox();
        hBox.setSpacing(P2LibConst.SPACING_HBOX);
        hBox.getChildren().addAll(cboSearch, btnSearch);
        HBox.setHgrow(cboSearch, Priority.ALWAYS);
        vBox.getChildren().addAll(new Label("Livesuche Audio"), hBox);
        vBoxTab.getChildren().add(vBox);

        Button btnSearchUrl = new Button();
        btnSearchUrl.setGraphic(P2IconFactory.P2ICON.BTN_SEARCH_S.getFontIcon());
        btnSearchUrl.getStyleClass().add("buttonLow");
        btnSearchUrl.setTooltip(new Tooltip("Suche starten"));
        btnSearchUrl.setOnAction(a -> searchUrl());
        btnSearchUrl.disableProperty().bind((ProgConfig.LIVE_FILM_GUI_SEARCH_URL_AUDIO.isEmpty())
                .or(LiveFactory.getProgressProperty(LiveFactory.CHANNEL.AUDIO).isNotEqualTo(LiveFactory.PROGRESS_NULL)));

        final PCboString cboSearchUrl;
        cboSearchUrl = new PCboString(progData.stringFilterLists.getFilterListLiveAudio(),
                ProgConfig.LIVE_FILM_GUI_SEARCH_URL_AUDIO);
        vBox = new VBox(2);
        hBox = new HBox();
        hBox.setSpacing(P2LibConst.SPACING_HBOX);
        hBox.getChildren().addAll(cboSearchUrl, btnSearchUrl);
        HBox.setHgrow(cboSearchUrl, Priority.ALWAYS);
        vBox.getChildren().addAll(new Label("URL Audio-Seite"), hBox);
        vBoxTab.getChildren().add(vBox);
    }

    private void searchAudio() {
        lblCount.setText("");
        new Thread(() -> new LiveSearchAudio().loadLive(audioDto)).start();
    }

    private void searchUrl() {
        lblCount.setText("");
        new Thread(() -> new LiveSearchAudio().loadUrl(audioDto)).start();
    }

    private void addProgress() {
        final ProgressBar progress = new ProgressBar();
        final Button btnStop = new Button();
        final Button btnClear = new Button();

        progress.setMaxHeight(Double.MAX_VALUE);
        btnClear.setGraphic(P2IconFactory.P2ICON.P2_BTN_CLEAR_FILTER_S.getFontIcon());
        btnClear.getStyleClass().add("buttonLow");
        btnClear.setTooltip(new Tooltip("Suche löschen"));
        btnClear.setOnAction(a -> {
            ProgConfig.LIVE_FILM_GUI_SEARCH_AUDIO.set("");
            ProgConfig.LIVE_FILM_GUI_SEARCH_URL_AUDIO.set("");
        });

        btnStop.setGraphic(P2IconFactory.P2ICON.BTN_CLEAR_S.getFontIcon());
        btnStop.getStyleClass().add("buttonLow");
        btnStop.setOnAction(a -> audioDto.setStop(true));
        progress.progressProperty().bind(LiveFactory.getProgressProperty(LiveFactory.CHANNEL.AUDIO));
        progress.setMaxWidth(Double.MAX_VALUE);

        LiveFactory.getProgressProperty(LiveFactory.CHANNEL.AUDIO).addListener((u, o, n) -> {
            final String text = LiveFactory.getActProperty(LiveFactory.CHANNEL.AUDIO).get() + " / " +
                    LiveFactory.getMaxProperty(LiveFactory.CHANNEL.AUDIO).get();
            lblCount.setText(text);
        });

        lblCount.visibleProperty().bind(LiveFactory.getProgressProperty(LiveFactory.CHANNEL.AUDIO).greaterThan(-1).and(
                LiveFactory.getMaxProperty(LiveFactory.CHANNEL.AUDIO).greaterThan(0)));
        lblCount.managedProperty().bind(lblCount.visibleProperty());
        progress.visibleProperty().bind(LiveFactory.getProgressProperty(LiveFactory.CHANNEL.AUDIO).greaterThan(-1));
        btnStop.visibleProperty().bind(LiveFactory.getProgressProperty(LiveFactory.CHANNEL.AUDIO).greaterThan(-1));
        btnClear.visibleProperty().bind(LiveFactory.getProgressProperty(LiveFactory.CHANNEL.AUDIO).greaterThan(-1).not());
        btnClear.managedProperty().bind(btnClear.visibleProperty());

        HBox hBox = new HBox(P2LibConst.SPACING_HBOX);
        hBox.setAlignment(Pos.CENTER_RIGHT);
        hBox.getChildren().addAll(lblCount, progress, btnStop, btnClear);
        HBox.setHgrow(progress, Priority.ALWAYS);
        VBox vBox = new VBox();
        vBox.getChildren().addAll(P2GuiTools.getDistance(5), hBox);
        vBoxTab.getChildren().addAll(vBox);
    }
}
