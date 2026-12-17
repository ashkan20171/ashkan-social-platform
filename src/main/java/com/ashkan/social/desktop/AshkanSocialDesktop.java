package com.ashkan.social.desktop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

/** Lightweight JavaFX client for the shared Ashkan Social REST API. */
public class AshkanSocialDesktop extends Application {
    private final HttpClient http = HttpClient.newBuilder().cookieHandler(new java.net.CookieManager()).build();
    private final ObjectMapper json = new ObjectMapper();
    private String baseUrl = "http://localhost:8080";
    private VBox feed;
    private Label status;
    private TextField username;
    private PasswordField password;
    private String displayName = "Guest";
    private String csrfToken;
    private String usernameValue;
    private JsonNode currentUser;
    private ListView<String> communityList;
    private VBox communitiesPanel;
    private HBox workspaceToolbar;
    private ScrollPane feedScroll;
    private TextArea communityMessages;
    private TextField communityInput;
    private Long selectedGroupId;
    private java.net.http.WebSocket notificationSocket;

    @Override public void start(Stage stage) {
        Label logo = new Label("a.  Ashkan Social"); logo.setStyle("-fx-font-size:25px;-fx-font-weight:800;-fx-text-fill:#f7f5ff;");
        Label tagline = new Label("Your people. Your stories. Your space."); tagline.setStyle("-fx-text-fill:#c9c4e7;-fx-font-size:12px;");
        VBox hero = new VBox(7, logo, tagline); hero.setPadding(new Insets(25,28,20,28));
        hero.setStyle("-fx-background-color:linear-gradient(to right,#292846,#554b83);-fx-background-radius:18;");
        username = new TextField(); username.setPromptText("Username"); styleField(username);
        password = new PasswordField(); password.setPromptText("Password"); styleField(password);
        Button signIn = new Button("Sign in"); signIn.setStyle(primaryButton()); signIn.setOnAction(e -> login());
        Button refresh = new Button("Refresh feed"); refresh.setStyle(secondaryButton()); refresh.setOnAction(e -> loadFeed());
        HBox auth = new HBox(9, username, password, signIn); auth.setAlignment(Pos.CENTER_LEFT);
        Label section = new Label("The latest"); section.setStyle("-fx-font-size:19px;-fx-font-weight:800;-fx-text-fill:#25243d;");
        feed = new VBox(12); feed.setPadding(new Insets(4,0,20,0));
        ScrollPane scroll = new ScrollPane(feed); scroll.setFitToWidth(true); scroll.setStyle("-fx-background:#f5f6fb;-fx-background-color:transparent;");
        status = new Label("Connect to your Ashkan Social server at localhost:8080"); status.setStyle("-fx-text-fill:#77768e;-fx-font-size:11px;");
        Region spacer = new Region();
        TextField searchBox = new TextField(); searchBox.setPromptText("Search people and posts"); searchBox.setPrefWidth(190);
        Button search = new Button("Discover"); search.setStyle(secondaryButton()); search.setOnAction(e -> search(searchBox.getText()));
        Button profile = new Button("Edit profile"); profile.setStyle(secondaryButton()); profile.setOnAction(e -> editProfile());
        HBox toolbar = new HBox(8, section, spacer, searchBox, search, profile, refresh); HBox.setHgrow(spacer, Priority.ALWAYS);
        communitiesPanel = buildCommunityPanel();
        workspaceToolbar = toolbar;
        feedScroll = scroll;
        communitiesPanel.setVisible(false); communitiesPanel.setManaged(false);
        workspaceToolbar.setVisible(false); workspaceToolbar.setManaged(false);
        feedScroll.setVisible(false); feedScroll.setManaged(false);
        VBox root = new VBox(17, hero, auth, communitiesPanel, workspaceToolbar, feedScroll, status); VBox.setVgrow(scroll, Priority.ALWAYS);
        root.setPadding(new Insets(24)); root.setStyle("-fx-background-color:#f5f6fb;");
        stage.setTitle("Ashkan Social — Desktop"); stage.setMinWidth(760); stage.setMinHeight(620); stage.setScene(new Scene(root,900,760)); stage.show();
    }

    private VBox buildCommunityPanel() {
        Label title = new Label("Communities & channels");
        title.setStyle("-fx-font-size:17px;-fx-font-weight:800;-fx-text-fill:#282740;");
        communityList = new ListView<>(); communityList.setPrefWidth(245); communityList.setPrefHeight(170);
        communityList.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, value) -> {
            if (value != null) {
                try { selectedGroupId = Long.parseLong(value.substring(0, value.indexOf('|'))); loadCommunityMessages(); }
                catch (RuntimeException ignored) { selectedGroupId = null; }
            }
        });
        communityMessages = new TextArea(); communityMessages.setEditable(false); communityMessages.setWrapText(true);
        communityMessages.setPromptText("Select a community to view its messages"); communityMessages.setPrefRowCount(7);
        communityInput = new TextField(); communityInput.setPromptText("Write a community message…");
        Button send = new Button("Send"); send.setStyle(primaryButton()); send.setOnAction(e -> sendCommunityMessage());
        HBox composer = new HBox(8, communityInput, send); HBox.setHgrow(communityInput, Priority.ALWAYS);
        VBox conversation = new VBox(7, communityMessages, composer); VBox.setVgrow(communityMessages, Priority.ALWAYS);
        ChoiceBox<String> kind = new ChoiceBox<>(); kind.getItems().addAll("GROUP", "CHANNEL"); kind.setValue("GROUP");
        ChoiceBox<String> visibility = new ChoiceBox<>(); visibility.getItems().addAll("PUBLIC", "PRIVATE"); visibility.setValue("PUBLIC");
        TextField name = new TextField(); name.setPromptText("Community name");
        Button create = new Button("Create"); create.setStyle(secondaryButton()); create.setOnAction(e -> createCommunity(name.getText(), kind.getValue(), visibility.getValue()));
        Button refresh = new Button("Refresh"); refresh.setStyle(secondaryButton()); refresh.setOnAction(e -> loadCommunities());
        Button join = new Button("Join selected"); join.setStyle(secondaryButton()); join.setOnAction(e -> joinSelectedCommunity());
        HBox createRow = new HBox(7, name, kind, visibility, create); HBox.setHgrow(name, Priority.ALWAYS);
        HBox actions = new HBox(7, refresh, join);
        VBox left = new VBox(7, new Label("Discover / your communities"), communityList, actions);
        HBox.setHgrow(conversation, Priority.ALWAYS); HBox content = new HBox(12, left, conversation);
        VBox panel = new VBox(9, title, createRow, content); panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color:white;-fx-background-radius:15;-fx-border-color:#e9e7f2;-fx-border-radius:15;");
        return panel;
    }

    private void loadCommunities() {
        HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/api/groups")).GET().build();
        http.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(r -> Platform.runLater(() -> {
            try {
                JsonNode groups = json.readTree(r.body()); communityList.getItems().clear();
                for (JsonNode group : groups) {
                    String line = group.path("id").asText() + "|" + group.path("name").asText()
                            + " · " + group.path("kind").asText() + " · " + group.path("members").asText() + " members"
                            + (group.path("joined").asBoolean() ? " · joined" : " · public");
                    communityList.getItems().add(line);
                }
                status.setText("Loaded " + groups.size() + " communities.");
            } catch (Exception ex) { status.setText("Could not read communities response."); }
        })).exceptionally(ex -> { Platform.runLater(() -> status.setText("Could not load communities.")); return null; });
    }

    private void createCommunity(String name, String kind, String visibility) {
        if (csrfToken == null) { status.setText("Sign in before creating a community."); return; }
        if (name == null || name.isBlank()) { status.setText("Enter a community name."); return; }
        try {
            String body = json.writeValueAsString(java.util.Map.of("name", name.trim(), "description", "Created from Ashkan Social Desktop", "kind", kind, "visibility", visibility));
            HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/api/groups")).header("Content-Type", "application/json")
                    .header("X-Ashkan-CSRF", csrfToken).POST(HttpRequest.BodyPublishers.ofString(body)).build();
            http.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(r -> Platform.runLater(() -> {
                if (r.statusCode() >= 400) { status.setText("Could not create community: " + r.body()); return; }
                status.setText("Community created."); loadCommunities();
            }));
        } catch (Exception ex) { status.setText("Could not create community: " + ex.getMessage()); }
    }

    private void joinSelectedCommunity() {
        if (selectedGroupId == null || csrfToken == null) { status.setText("Select a public community and sign in first."); return; }
        HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/api/groups/" + selectedGroupId + "/join"))
                .header("X-Ashkan-CSRF", csrfToken).POST(HttpRequest.BodyPublishers.noBody()).build();
        http.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(r -> Platform.runLater(() -> {
            if (r.statusCode() >= 400) status.setText("Could not join: " + r.body()); else { status.setText("Joined community."); loadCommunities(); loadCommunityMessages(); }
        }));
    }

    private void loadCommunityMessages() {
        if (selectedGroupId == null) return;
        HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/api/groups/" + selectedGroupId + "/messages")).GET().build();
        http.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(r -> Platform.runLater(() -> {
            if (r.statusCode() >= 400) { communityMessages.setText("Join this community to read messages.\n" + r.body()); return; }
            try {
                JsonNode messages = json.readTree(r.body()); StringBuilder text = new StringBuilder();
                for (JsonNode message : messages) text.append(message.path("senderUsername").asText()).append(": ")
                        .append(message.path("deleted").asBoolean() ? "[message deleted]" : message.path("content").asText())
                        .append(message.path("edited").asBoolean() ? " (edited)" : "").append("\n");
                communityMessages.setText(text.toString());
            } catch (Exception ex) { communityMessages.setText("Invalid message history response."); }
        }));
    }

    private void sendCommunityMessage() {
        if (selectedGroupId == null || csrfToken == null) { status.setText("Select a joined community and sign in first."); return; }
        String content = communityInput.getText().trim(); if (content.isEmpty()) return;
        try {
            String body = json.writeValueAsString(java.util.Map.of("content", content));
            HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/api/groups/" + selectedGroupId + "/messages"))
                    .header("Content-Type", "application/json").header("X-Ashkan-CSRF", csrfToken)
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            http.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(r -> Platform.runLater(() -> {
                if (r.statusCode() >= 400) status.setText("Message failed: " + r.body());
                else { communityInput.clear(); loadCommunityMessages(); }
            }));
        } catch (Exception ex) { status.setText("Could not send message: " + ex.getMessage()); }
    }

    private void styleField(TextField f){f.setStyle("-fx-background-color:white;-fx-background-radius:9;-fx-border-color:#e8e7f0;-fx-border-radius:9;-fx-padding:10 12;-fx-pref-width:175;");}

    private void search(String query) {
        if (query == null || query.trim().length() < 2) { status.setText("Enter at least 2 characters to search."); return; }
        try {
            String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
            HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/api/search?q=" + encoded)).GET().build();
            http.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(r -> Platform.runLater(() -> {
                try {
                    if (r.statusCode() >= 400) { status.setText("Search failed: " + r.body()); return; }
                    JsonNode result = json.readTree(r.body()); StringBuilder text = new StringBuilder("PEOPLE\n");
                    for (JsonNode user : result.path("users")) text.append("• ").append(user.path("displayName").asText(user.path("username").asText()))
                            .append("  @").append(user.path("username").asText()).append(" · ").append(user.path("followers").asText()).append(" followers\n");
                    text.append("\nPOSTS\n");
                    for (JsonNode post : result.path("posts")) text.append("• @").append(post.path("author").path("username").asText()).append(": ")
                            .append(post.path("content").asText()).append("\n\n");
                    Alert alert = new Alert(Alert.AlertType.INFORMATION); alert.setTitle("Ashkan Social Discover");
                    alert.setHeaderText("Search results for: " + query.trim()); alert.setContentText(text.toString());
                    alert.getDialogPane().setPrefWidth(560); alert.showAndWait();
                } catch (Exception ex) { status.setText("Could not read search results."); }
            })).exceptionally(ex -> { Platform.runLater(() -> status.setText("Search service unavailable.")); return null; });
        } catch (Exception ex) { status.setText("Could not search: " + ex.getMessage()); }
    }

    private void editProfile() {
        if (csrfToken == null || currentUser == null) { status.setText("Sign in before editing your profile."); return; }
        Dialog<ButtonType> dialog = new Dialog<>(); dialog.setTitle("Edit your profile"); dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField name = new TextField(currentUser.path("displayName").asText(""));
        TextArea bio = new TextArea(currentUser.path("bio").asText("")); bio.setPrefRowCount(3);
        TextField avatar = new TextField(currentUser.path("avatarUrl").asText(""));
        TextField cover = new TextField(currentUser.path("coverUrl").asText(""));
        TextField website = new TextField(currentUser.path("website").asText(""));
        TextField location = new TextField(currentUser.path("location").asText(""));
        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(9); grid.setPadding(new Insets(12));
        grid.addRow(0, new Label("Display name"), name); grid.addRow(1, new Label("Bio"), bio);
        grid.addRow(2, new Label("Avatar URL"), avatar); grid.addRow(3, new Label("Cover URL"), cover);
        grid.addRow(4, new Label("Website"), website); grid.addRow(5, new Label("Location"), location);
        GridPane.setHgrow(name, Priority.ALWAYS); GridPane.setHgrow(bio, Priority.ALWAYS); GridPane.setHgrow(avatar, Priority.ALWAYS);
        GridPane.setHgrow(cover, Priority.ALWAYS); GridPane.setHgrow(website, Priority.ALWAYS); GridPane.setHgrow(location, Priority.ALWAYS);
        dialog.getDialogPane().setContent(grid); dialog.getDialogPane().setPrefWidth(620);
        dialog.showAndWait().filter(button -> button == ButtonType.OK).ifPresent(button -> {
            try {
                java.util.Map<String, String> values = new java.util.HashMap<>();
                values.put("displayName", name.getText()); values.put("bio", bio.getText()); values.put("avatarUrl", avatar.getText());
                values.put("coverUrl", cover.getText()); values.put("website", website.getText()); values.put("location", location.getText());
                String body = json.writeValueAsString(values);
                HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/api/profile")).header("Content-Type", "application/json")
                        .header("X-Ashkan-CSRF", csrfToken).PUT(HttpRequest.BodyPublishers.ofString(body)).build();
                http.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(r -> Platform.runLater(() -> {
                    if (r.statusCode() >= 400) { status.setText("Profile update failed: " + r.body()); return; }
                    try { currentUser = json.readTree(r.body()); displayName = currentUser.path("displayName").asText(displayName); status.setText("Profile updated successfully."); }
                    catch (Exception ex) { status.setText("Profile updated, but response could not be read."); }
                })).exceptionally(ex -> { Platform.runLater(() -> status.setText("Could not update profile.")); return null; });
            } catch (Exception ex) { status.setText("Could not update profile: " + ex.getMessage()); }
        });
    }

    private String primaryButton(){return "-fx-background-color:#8172e9;-fx-text-fill:white;-fx-font-weight:bold;-fx-background-radius:9;-fx-padding:11 18;";}
    private String secondaryButton(){return "-fx-background-color:#ebe9fb;-fx-text-fill:#6558c7;-fx-font-weight:bold;-fx-background-radius:9;-fx-padding:10 15;";}

    private void revealWorkspace() {
        communitiesPanel.setVisible(true); communitiesPanel.setManaged(true);
        workspaceToolbar.setVisible(true); workspaceToolbar.setManaged(true);
        feedScroll.setVisible(true); feedScroll.setManaged(true);
    }

    private void login(){try{String body=json.writeValueAsString(java.util.Map.of("username",username.getText(),"password",password.getText()));HttpRequest req=HttpRequest.newBuilder(URI.create(baseUrl+"/api/auth/login")).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();http.sendAsync(req,HttpResponse.BodyHandlers.ofString()).thenAccept(r->Platform.runLater(()->{try{JsonNode n=json.readTree(r.body());if(r.statusCode()>=400){status.setText(n.path("error").asText("Sign in failed"));return;}displayName=n.path("user").path("displayName").asText("Member");usernameValue=n.path("user").path("username").asText(null);currentUser=n.path("user");csrfToken=n.path("csrfToken").asText(null);status.setText("Welcome, "+displayName+" — connected to the shared account.");revealWorkspace();connectNotificationSocket();loadFeed();loadCommunities();}catch(Exception ex){status.setText("Could not read server response.");}}));}catch(Exception ex){status.setText("Could not connect: "+ex.getMessage());}}

    private void connectNotificationSocket() {
        String wsUrl = baseUrl.replaceFirst("^http", "ws") + "/ws/notifications";
        http.newWebSocketBuilder().buildAsync(URI.create(wsUrl), new java.net.http.WebSocket.Listener() {
            @Override public void onOpen(java.net.http.WebSocket webSocket) { notificationSocket = webSocket; webSocket.request(1); }
            @Override public java.util.concurrent.CompletionStage<?> onText(java.net.http.WebSocket webSocket, CharSequence data, boolean last) {
                if (last) {
                    try {
                        JsonNode packet = json.readTree(data.toString());
                        if ("notification".equals(packet.path("type").asText())) {
                            JsonNode item = packet.path("data");
                            String actor = item.path("actorUsername").asText("Ashkan Social");
                            String message = item.path("message").asText("New activity");
                            Platform.runLater(() -> status.setText("New notification from @" + actor + ": " + message));
                        }
                    } catch (Exception ignored) { }
                }
                webSocket.request(1);
                return null;
            }
            @Override public java.util.concurrent.CompletionStage<?> onClose(java.net.http.WebSocket webSocket, int statusCode, String reason) {
                if (notificationSocket == webSocket) notificationSocket = null;
                return null;
            }
            @Override public void onError(java.net.http.WebSocket webSocket, Throwable error) {
                Platform.runLater(() -> status.setText("Live notifications are temporarily unavailable."));
            }
        }).exceptionally(error -> { Platform.runLater(() -> status.setText("Could not connect to live notifications.")); return null; });
    }

    private void loadFeed(){HttpRequest req=HttpRequest.newBuilder(URI.create(baseUrl+"/api/feed")).GET().build();http.sendAsync(req,HttpResponse.BodyHandlers.ofString()).thenAccept(r->Platform.runLater(()->renderFeed(r.body(),r.statusCode()))).exceptionally(ex->{Platform.runLater(()->status.setText("Server unavailable. Start the web server first."));return null;});}
    private void renderFeed(String body,int code){feed.getChildren().clear();if(code>=400){status.setText("Could not load feed.");return;}try{JsonNode posts=json.readTree(body);for(JsonNode p:posts){String name=p.path("author").path("displayName").asText("Ashkan member");String handle=p.path("author").path("username").asText("member");Label author=new Label(name+"   @"+handle);author.setStyle("-fx-font-weight:bold;-fx-text-fill:#6258b9;-fx-font-size:12px;");Label content=new Label(p.path("content").asText());content.setWrapText(true);content.setStyle("-fx-font-size:14px;-fx-text-fill:#282740;-fx-padding:12 0;");Label stats=new Label("♡ "+p.path("likes").asLong()+"     ·     "+p.path("comments").asLong()+" comments");stats.setStyle("-fx-text-fill:#88869d;-fx-font-size:11px;");VBox card=new VBox(5,author,content,stats);card.setPadding(new Insets(17));card.setStyle("-fx-background-color:white;-fx-background-radius:14;-fx-border-color:#eae9f1;-fx-border-radius:14;");feed.getChildren().add(card);}status.setText(posts.size()+" posts · Shared with the Ashkan Social web platform.");}catch(Exception e){status.setText("Invalid feed response.");}}
    public static void main(String[] args){launch(args);}
}
