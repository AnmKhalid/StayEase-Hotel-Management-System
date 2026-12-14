package com.stayease;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.mindrot.jbcrypt.BCrypt;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Stage stage;
    private String currentName, currentRole;
    private BorderPane shell;
    private VBox content;
    private Label pageTitle, pageSubtitle;
    private static final String[] NAV={"Overview","Rooms","Guests","Reservations","Check-in / Check-out","Billing & Payments","Staff","Reports"};
    private static final String[] ROOM_TYPES={"STANDARD","DELUXE","SUITE"};
    private static final String[] ROOM_STATES={"AVAILABLE","MAINTENANCE","INACTIVE"};

    @Override public void start(Stage s) {
        stage=s; Db.init(); showLogin();
    }
    private void showLogin(){
        VBox left=new VBox(18); left.getStyleClass().add("login-left");
        Label logo=new Label("STAYEASE"); logo.getStyleClass().add("logo-large");
        Label slogan=new Label("Hospitality,\nmade effortless."); slogan.getStyleClass().add("login-slogan");
        Region spacer=new Region(); VBox.setVgrow(spacer,Priority.ALWAYS);
        left.getChildren().addAll(logo,slogan,spacer,new Label("ROOMS  •  GUESTS  •  RESERVATIONS"));
        VBox form=new VBox(15); form.setMaxWidth(370); form.setAlignment(Pos.CENTER_LEFT); form.getStyleClass().add("login-form");
        Label title=new Label("Welcome back"); title.getStyleClass().add("title");
        Label sub=new Label("Sign in to your hotel workspace"); sub.getStyleClass().add("muted");
        TextField email=new TextField("admin@stayease.local"); email.setPromptText("Email address");
        PasswordField pass=new PasswordField(); pass.setPromptText("Password"); pass.setText("Admin@123");
        Label error=new Label(); error.getStyleClass().add("error");
        Button sign=new Button("Sign in  →"); sign.getStyleClass().add("primary"); sign.setMaxWidth(Double.MAX_VALUE);
        sign.setOnAction(e->{try{
            User u=Db.login(email.getText().trim(),pass.getText());
            if(u==null){error.setText("Incorrect email or password.");return;}
            currentName=u.name;currentRole=u.role;showDashboard();
        }catch(Exception ex){error.setText("Cannot connect to MySQL: "+ex.getMessage());}});
        pass.setOnAction(e->sign.fire());
        form.getChildren().addAll(title,sub,new Label("EMAIL ADDRESS"),email,new Label("PASSWORD"),pass,error,sign,
          new Label("DEMO ADMIN  •  admin@stayease.local"),new Label("Temporary password: Admin@123"));
        HBox layout=new HBox(left,new StackPane(form)); HBox.setHgrow(left,Priority.ALWAYS);
        ((StackPane)layout.getChildren().get(1)).setStyle("-fx-background-color:#F5F7F8;"); 
        Scene scene=new Scene(layout,1180,760);scene.getStylesheets().add(css());
        stage.setTitle("StayEase | Hotel Management");stage.setMinWidth(1000);stage.setMinHeight(680);stage.setScene(scene);stage.show();
    }
    private String css(){return getClass().getResource("/theme.css").toExternalForm();}
    private void showDashboard(){
        shell=new BorderPane(); shell.getStyleClass().add("app");
        VBox sidebar=new VBox(8);sidebar.getStyleClass().add("sidebar");sidebar.setPrefWidth(235);
        Label logo=new Label("STAYEASE");logo.getStyleClass().add("logo");
        Label caption=new Label("HOTEL OPERATIONS");caption.getStyleClass().add("side-caption");
        sidebar.getChildren().addAll(logo,caption,new Separator(),navLabel("WORKSPACE"));
        for(String n:NAV){
            if(currentRole.equals("RECEPTIONIST")&&(n.equals("Staff")||n.equals("Reports"))) continue;
            Button b=new Button(navIcon(n)+"  "+n);b.getStyleClass().add("nav");b.setMaxWidth(Double.MAX_VALUE);b.setOnAction(e->showPage(n));sidebar.getChildren().add(b);
        }
        Region push=new Region();VBox.setVgrow(push,Priority.ALWAYS);
        Button logout=new Button("↪  Sign out");logout.getStyleClass().add("nav");logout.setMaxWidth(Double.MAX_VALUE);logout.setOnAction(e->showLogin());
        sidebar.getChildren().addAll(push,logout,new Label("DESKTOP EDITION  •  v2.0"));
        shell.setLeft(sidebar);showPage("Overview");
        Scene scene=new Scene(shell,1280,820);scene.getStylesheets().add(css());stage.setScene(scene);stage.setMaximized(true);
    }
    private Label navLabel(String s){Label l=new Label(s);l.getStyleClass().add("nav-heading");return l;}
    private String navIcon(String s){return switch(s){case "Overview"->"▦";case "Rooms"->"▤";case "Guests"->"♙";case "Reservations"->"▣";case "Check-in / Check-out"->"⇄";case "Billing & Payments"->"＄";case "Staff"->"♧";default->"▥";};}
    private void showPage(String name){
        pageTitle=new Label(name);pageTitle.getStyleClass().add("page-title");
        pageSubtitle=new Label("Manage your hotel's daily operations.");pageSubtitle.getStyleClass().add("muted");
        HBox top=new HBox(12,pageTitle);top.setAlignment(Pos.CENTER_LEFT);
        VBox wrapper=new VBox(22);wrapper.getStyleClass().add("page");wrapper.getChildren().addAll(top,pageSubtitle);
        content=wrapper;shell.setCenter(wrapper);
        switch(name){
            case "Overview"->overview();
            case "Rooms"->rooms();
            case "Guests"->guests();
            case "Reservations"->reservations();
            case "Check-in / Check-out"->checkin();
            case "Billing & Payments"->billing();
            case "Staff"->staff();
            case "Reports"->reports();
        }
    }
    private void overview(){
        pageSubtitle.setText("Welcome back, "+currentName+" — here's today's hotel snapshot.");
        HBox stats=new HBox(12);
        stats.getChildren().addAll(
    stat("TOTAL ROOMS", String.valueOf(qCount("SELECT COUNT(*) FROM rooms"))),
    stat("AVAILABLE TODAY", String.valueOf(qCount("SELECT COUNT(*) FROM rooms r WHERE r.status='AVAILABLE' AND NOT EXISTS(SELECT 1 FROM bookings b WHERE b.room_id=r.room_id AND b.status IN ('CONFIRMED','CHECKED_IN') AND CURRENT_DATE>=b.check_in AND CURRENT_DATE<b.check_out)"))),
    stat("ACTIVE BOOKINGS", String.valueOf(qCount("SELECT COUNT(*) FROM bookings WHERE status IN ('CONFIRMED','CHECKED_IN')"))),
    stat("GUESTS", String.valueOf(qCount("SELECT COUNT(*) FROM guests"))),
    stat("REVENUE", money(qDouble("SELECT COALESCE(SUM(amount),0) FROM payments WHERE payment_status='PAID'")))
     );
        content.getChildren().add(stats);
        Label quick=new Label("Quick actions");quick.getStyleClass().add("section-title");
        GridPane cards=new GridPane();cards.setHgap(14);cards.setVgap(14);
        String[][] data={{"Room inventory","Maintain room categories, rates and status.","Rooms"},{"Guest directory","Create and update guest profiles.","Guests"},{"New reservation","Reserve a room and prevent date conflicts.","Reservations"},{"Front desk","Check guests in and complete check-outs.","Check-in / Check-out"},{"Payments","Record payments and issue invoices.","Billing & Payments"},{"Performance","Review revenue and occupancy.","Reports"}};
        for(int i=0;i<data.length;i++){final String target=data[i][2];VBox card=new VBox(10,new Label(String.format("%02d / HOTEL OPERATIONS",i+1)),new Label(data[i][0]),new Label(data[i][1]));card.getStyleClass().add("module-card");Button go=new Button("Open module →");go.getStyleClass().add("text-button");go.setOnAction(e->showPage(target));card.getChildren().add(go);cards.add(card,i%3,i/3);}
        content.getChildren().addAll(quick,cards);
    }
    private VBox stat(String title,String value){VBox v=new VBox(9,new Label(title),new Label(value),new Label("Live database metric"));v.getStyleClass().add("stat");((Label)v.getChildren().get(0)).getStyleClass().add("stat-cap");((Label)v.getChildren().get(1)).getStyleClass().add("stat-value");((Label)v.getChildren().get(2)).getStyleClass().add("stat-note");return v;}
    private void rooms(){
        pageSubtitle.setText("Manage room numbers, categories, nightly rates and operational status.");
        TableView<Row> t=table("room_id","room_number","room_type","floor_no","price_per_night","status");
        HBox actions=new HBox(10);Button add=btn("＋ Add room","primary"),edit=btn("Edit selected","secondary"),del=btn("Delete selected","danger"),refresh=btn("Refresh","secondary");
        add.setOnAction(e->roomDialog(null,()->load(t,"SELECT room_id,room_number,room_type,floor_no,price_per_night,status FROM rooms ORDER BY room_number")));
        edit.setOnAction(e->{Row r=t.getSelectionModel().getSelectedItem();if(r!=null)roomDialog(r,()->load(t,"SELECT room_id,room_number,room_type,floor_no,price_per_night,status FROM rooms ORDER BY room_number"));});
        del.setOnAction(e->{Row r=t.getSelectionModel().getSelectedItem();if(r!=null)run("DELETE FROM rooms WHERE room_id=?",r.get("room_id"),()->load(t,"SELECT room_id,room_number,room_type,floor_no,price_per_night,status FROM rooms"));});
        refresh.setOnAction(e->load(t,"SELECT room_id,room_number,room_type,floor_no,price_per_night,status FROM rooms ORDER BY room_number"));
        actions.getChildren().addAll(add,edit,del,refresh);load(t,"SELECT room_id,room_number,room_type,floor_no,price_per_night,status FROM rooms ORDER BY room_number");content.getChildren().addAll(actions,t);
    }
    private void roomDialog(Row r,Runnable done){
        Dialog<ButtonType>d=dialog(r==null?"Add room":"Edit room");TextField no=field(r,"room_number"),floor=field(r,"floor_no"),rate=field(r,"price_per_night");ComboBox<String> type=new ComboBox<>(FXCollections.observableArrayList(ROOM_TYPES));ComboBox<String> status=new ComboBox<>(FXCollections.observableArrayList(ROOM_STATES));
        type.setValue(r==null?"STANDARD":r.get("room_type"));status.setValue(r==null?"AVAILABLE":r.get("status"));
        VBox box=form("Room number",no,"Room category",type,"Floor",floor,"Nightly rate",rate,"Status",status);d.getDialogPane().setContent(box);d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        d.showAndWait().ifPresent(b->{if(b==ButtonType.OK)try{if(r==null)Db.exec("INSERT INTO rooms(room_number,room_type,floor_no,price_per_night,status) VALUES(?,?,?,?,?)",no.getText(),type.getValue(),Integer.parseInt(floor.getText()),new BigDecimal(rate.getText()),status.getValue());else Db.exec("UPDATE rooms SET room_number=?,room_type=?,floor_no=?,price_per_night=?,status=? WHERE room_id=?",no.getText(),type.getValue(),Integer.parseInt(floor.getText()),new BigDecimal(rate.getText()),status.getValue(),r.get("room_id"));done.run();}catch(Exception ex){error(ex);}});
    }
    private void guests(){
        pageSubtitle.setText("Maintain guest profiles and contact information.");
        TableView<Row> t=table("guest_id","full_name","phone","email","address");
        Button add=btn("＋ Add guest","primary"),edit=btn("Edit selected","secondary"),del=btn("Delete selected","danger"),refresh=btn("Refresh","secondary");
        add.setOnAction(e->guestDialog(null,()->load(t,"SELECT guest_id,full_name,phone,email,address FROM guests ORDER BY guest_id DESC")));
        edit.setOnAction(e->{Row r=t.getSelectionModel().getSelectedItem();if(r!=null)guestDialog(r,()->load(t,"SELECT guest_id,full_name,phone,email,address FROM guests ORDER BY guest_id DESC"));});
        del.setOnAction(e->{Row r=t.getSelectionModel().getSelectedItem();if(r!=null)run("DELETE FROM guests WHERE guest_id=?",r.get("guest_id"),()->load(t,"SELECT guest_id,full_name,phone,email,address FROM guests"));});
        refresh.setOnAction(e->load(t,"SELECT guest_id,full_name,phone,email,address FROM guests ORDER BY guest_id DESC"));
        content.getChildren().addAll(new HBox(9,add,edit,del,refresh),t);load(t,"SELECT guest_id,full_name,phone,email,address FROM guests ORDER BY guest_id DESC");
    }
    private void guestDialog(Row r,Runnable done){
        Dialog<ButtonType>d=dialog(r==null?"Register guest":"Edit guest");TextField name=field(r,"full_name"),phone=field(r,"phone"),email=field(r,"email"),address=field(r,"address");
        d.getDialogPane().setContent(form("Full name",name,"Phone",phone,"Email",email,"Address",address));d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        d.showAndWait().ifPresent(b->{if(b==ButtonType.OK)try{if(name.getText().isBlank())throw new IllegalArgumentException("Guest name is required.");if(r==null)Db.exec("INSERT INTO guests(full_name,phone,email,address) VALUES(?,?,?,?)",name.getText(),phone.getText(),email.getText(),address.getText());else Db.exec("UPDATE guests SET full_name=?,phone=?,email=?,address=? WHERE guest_id=?",name.getText(),phone.getText(),email.getText(),address.getText(),r.get("guest_id"));done.run();}catch(Exception ex){error(ex);}});
    }
    private void reservations(){
        pageSubtitle.setText("Create and track reservations. Overlapping dates for the same room are blocked.");
        TableView<Row> t=table("booking_id","booking_code","guest","room_number","check_in","check_out","status");
        Button add=btn("＋ New reservation","primary"),cancel=btn("Cancel selected","danger"),refresh=btn("Refresh","secondary");
        add.setOnAction(e->bookingDialog(()->loadBookings(t)));
        cancel.setOnAction(e->{Row r=t.getSelectionModel().getSelectedItem();if(r!=null)run("UPDATE bookings SET status='CANCELLED' WHERE booking_id=? AND status='CONFIRMED'",r.get("booking_id"),()->loadBookings(t));});
        refresh.setOnAction(e->loadBookings(t));content.getChildren().addAll(new HBox(9,add,cancel,refresh),t);loadBookings(t);
    }
    private void bookingDialog(Runnable done){
        Dialog<ButtonType>d=dialog("Create reservation");ComboBox<String> guest=new ComboBox<>();ComboBox<String> room=new ComboBox<>();
        try{for(Row r:Db.query("SELECT guest_id,full_name FROM guests ORDER BY full_name"))guest.getItems().add(r.get("guest_id")+" | "+r.get("full_name"));
            for(Row r:Db.query("SELECT room_id,room_number,room_type,price_per_night FROM rooms WHERE status='AVAILABLE' ORDER BY room_number"))room.getItems().add(r.get("room_id")+" | "+r.get("room_number")+" | "+r.get("room_type")+" | "+r.get("price_per_night"));
        }catch(Exception ex){error(ex);}
        DatePicker in=new DatePicker(LocalDate.now()),out=new DatePicker(LocalDate.now().plusDays(1));
        d.getDialogPane().setContent(form("Guest (register in Guests first)",guest,"Room",room,"Check-in",in,"Check-out",out));d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        d.showAndWait().ifPresent(b->{if(b==ButtonType.OK)try{int gid=Integer.parseInt(guest.getValue().split(" \\| ")[0]),rid=Integer.parseInt(room.getValue().split(" \\| ")[0]);String code=Db.createBooking(gid,rid,in.getValue(),out.getValue());alert("Reservation created","Booking reference: "+code);done.run();}catch(Exception ex){error(ex);}});
    }
    private void loadBookings(TableView<Row> t){load(t,"SELECT b.booking_id,b.booking_code,g.full_name AS guest,r.room_number,b.check_in,b.check_out,b.status FROM bookings b JOIN guests g ON g.guest_id=b.guest_id JOIN rooms r ON r.room_id=b.room_id ORDER BY b.booking_id DESC");}
    private void checkin(){
        pageSubtitle.setText("Check guests in and complete departures for confirmed reservations.");
        TableView<Row> t=table("booking_id","booking_code","guest","room_number","check_in","check_out","status");
        Button in=btn("Check in selected","primary"),out=btn("Check out selected","secondary"),refresh=btn("Refresh","secondary");
        in.setOnAction(e->{Row r=t.getSelectionModel().getSelectedItem();if(r!=null)run("UPDATE bookings SET status='CHECKED_IN' WHERE booking_id=? AND status='CONFIRMED' AND check_in<=CURRENT_DATE",r.get("booking_id"),()->loadBookings(t));});
        out.setOnAction(e->{Row r=t.getSelectionModel().getSelectedItem();if(r!=null)run("UPDATE bookings SET status='CHECKED_OUT' WHERE booking_id=? AND status='CHECKED_IN'",r.get("booking_id"),()->loadBookings(t));});
        refresh.setOnAction(e->loadBookings(t));content.getChildren().addAll(new HBox(9,in,out,refresh),t);loadBookings(t);
    }
    private void billing(){
        pageSubtitle.setText("Record payments against a booking and review invoices.");
        TableView<Row> t=table("payment_id","booking_code","guest","amount","method","payment_status","paid_at");
        Button pay=btn("＋ Record payment","primary"),invoice=btn("Generate / view invoice","secondary"),refresh=btn("Refresh","secondary");
        pay.setOnAction(e->paymentDialog(()->loadPayments(t)));
        invoice.setOnAction(e->{Row r=t.getSelectionModel().getSelectedItem();if(r!=null)makeInvoice(Integer.parseInt(r.get("booking_id")));});
        refresh.setOnAction(e->loadPayments(t));content.getChildren().addAll(new HBox(9,pay,invoice,refresh),t);loadPayments(t);
    }
    private void loadPayments(TableView<Row> t){load(t,"SELECT p.payment_id,p.booking_id,b.booking_code,g.full_name AS guest,p.amount,p.method,p.payment_status,p.paid_at FROM payments p JOIN bookings b ON b.booking_id=p.booking_id JOIN guests g ON g.guest_id=b.guest_id ORDER BY p.payment_id DESC");}
    private void paymentDialog(Runnable done){
        Dialog<ButtonType>d=dialog("Record payment");ComboBox<String> booking=new ComboBox<>();try{for(Row r:Db.query("SELECT b.booking_id,b.booking_code,g.full_name FROM bookings b JOIN guests g ON g.guest_id=b.guest_id WHERE b.status IN ('CONFIRMED','CHECKED_IN','CHECKED_OUT')"))booking.getItems().add(r.get("booking_id")+" | "+r.get("booking_code")+" | "+r.get("full_name"));}catch(Exception ex){error(ex);}
        TextField amount=new TextField();amount.setPromptText("Amount");ComboBox<String> method=new ComboBox<>(FXCollections.observableArrayList("CASH","CARD","BANK_TRANSFER"));method.setValue("CASH");
        d.getDialogPane().setContent(form("Booking",booking,"Amount",amount,"Payment method",method));d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        d.showAndWait().ifPresent(b->{if(b==ButtonType.OK)try{int id=Integer.parseInt(booking.getValue().split(" \\| ")[0]);BigDecimal a=new BigDecimal(amount.getText());if(a.signum()<=0)throw new IllegalArgumentException("Amount must be positive.");Db.exec("INSERT INTO payments(booking_id,amount,method) VALUES(?,?,?)",id,a,method.getValue());makeInvoice(id);done.run();}catch(Exception ex){error(ex);}});
    }
    private void makeInvoice(int bookingId){
        try{
            Row r=Db.one("SELECT b.booking_id,b.booking_code,g.full_name, DATEDIFF(b.check_out,b.check_in) AS nights, r.price_per_night FROM bookings b JOIN guests g ON g.guest_id=b.guest_id JOIN rooms r ON r.room_id=b.room_id WHERE b.booking_id=?",bookingId);
            BigDecimal subtotal=r.decimal("price_per_night").multiply(BigDecimal.valueOf(r.integer("nights")));
            BigDecimal tax=subtotal.multiply(new BigDecimal("0.05")).setScale(2,java.math.RoundingMode.HALF_UP);BigDecimal total=subtotal.add(tax);
            Db.exec("INSERT INTO invoices(booking_id,subtotal,tax,total) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE subtotal=VALUES(subtotal),tax=VALUES(tax),total=VALUES(total)",bookingId,subtotal,tax,total);
            alert("Invoice • "+r.get("booking_code"),"Guest: "+r.get("full_name")+"\nNights: "+r.get("nights")+"\nRoom subtotal: "+money(subtotal.doubleValue())+"\nTax (5%): "+money(tax.doubleValue())+"\nTOTAL: "+money(total.doubleValue()));
        }catch(Exception ex){error(ex);}
    }
    private void staff(){
        pageSubtitle.setText("Manage user accounts and staff designations. Admin access only.");
        TableView<Row> t=table("user_id","full_name","email","role","department","designation","active");
        Button add=btn("＋ Add staff user","primary"),toggle=btn("Activate / deactivate","secondary"),refresh=btn("Refresh","secondary");
        add.setOnAction(e->staffDialog(()->load(t,"SELECT u.user_id,u.full_name,u.email,u.role,s.department,s.designation,u.active FROM users u LEFT JOIN staff s ON s.user_id=u.user_id ORDER BY u.user_id")));
        toggle.setOnAction(e->{Row r=t.getSelectionModel().getSelectedItem();if(r!=null&&!r.get("email").equals("admin@stayease.local"))run("UPDATE users SET active=NOT active WHERE user_id=?",r.get("user_id"),()->load(t,"SELECT u.user_id,u.full_name,u.email,u.role,s.department,s.designation,u.active FROM users u LEFT JOIN staff s ON s.user_id=u.user_id"));});
        refresh.setOnAction(e->load(t,"SELECT u.user_id,u.full_name,u.email,u.role,s.department,s.designation,u.active FROM users u LEFT JOIN staff s ON s.user_id=u.user_id ORDER BY u.user_id"));
        content.getChildren().addAll(new HBox(9,add,toggle,refresh),t);load(t,"SELECT u.user_id,u.full_name,u.email,u.role,s.department,s.designation,u.active FROM users u LEFT JOIN staff s ON s.user_id=u.user_id ORDER BY u.user_id");
    }
    private void staffDialog(Runnable done){
        Dialog<ButtonType>d=dialog("Create staff account");TextField name=new TextField(),email=new TextField(),department=new TextField(),designation=new TextField();PasswordField pass=new PasswordField();ComboBox<String> role=new ComboBox<>(FXCollections.observableArrayList("ADMIN","RECEPTIONIST"));role.setValue("RECEPTIONIST");
        d.getDialogPane().setContent(form("Full name",name,"Email",email,"Temporary password",pass,"Role",role,"Department",department,"Designation",designation));d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        d.showAndWait().ifPresent(b->{if(b==ButtonType.OK)try{if(name.getText().isBlank()||email.getText().isBlank()||pass.getText().length()<8)throw new IllegalArgumentException("Name/email required; password must be at least 8 characters.");Db.exec("INSERT INTO users(full_name,email,password_hash,role) VALUES(?,?,?,?)",name.getText(),email.getText(),BCrypt.hashpw(pass.getText(),BCrypt.gensalt(12)),role.getValue());Row u=Db.one("SELECT user_id FROM users WHERE email=?",email.getText());Db.exec("INSERT INTO staff(user_id,department,designation) VALUES(?,?,?)",u.get("user_id"),department.getText(),designation.getText());done.run();}catch(Exception ex){error(ex);}});
    }
    private void reports(){
        pageSubtitle.setText("Operational performance and financial summaries.");
       HBox stats = new HBox(12,
    stat("TOTAL BOOKINGS", String.valueOf(qCount("SELECT COUNT(*) FROM bookings"))),
    stat("CHECKED IN", String.valueOf(qCount("SELECT COUNT(*) FROM bookings WHERE status='CHECKED_IN'"))),
    stat("COMPLETED STAYS", String.valueOf(qCount("SELECT COUNT(*) FROM bookings WHERE status='CHECKED_OUT'"))),
    stat("TOTAL REVENUE", money(qDouble("SELECT COALESCE(SUM(amount),0) FROM payments WHERE payment_status='PAID'")))
);
        for(Node n:stats.getChildren())HBox.setHgrow(n,Priority.ALWAYS);
        TableView<Row> t=table("month","bookings","revenue");
        load(t,"SELECT DATE_FORMAT(paid_at,'%Y-%m') AS month,COUNT(DISTINCT booking_id) AS bookings,SUM(amount) AS revenue FROM payments WHERE payment_status='PAID' GROUP BY DATE_FORMAT(paid_at,'%Y-%m') ORDER BY month DESC");
        content.getChildren().addAll(stats,new Label("Monthly revenue summary"),t);
    }

    // Reusable UI and data helpers
    private TableView<Row> table(String...cols){
        TableView<Row> t=new TableView<>();t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);t.setPlaceholder(new Label("No records found."));
        for(String c:cols){TableColumn<Row,String> col=new TableColumn<>(pretty(c));col.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue().get(c)));t.getColumns().add(col);}
        VBox.setVgrow(t,Priority.ALWAYS);return t;
    }
    private String pretty(String s){return s.replace("_"," ").toUpperCase(Locale.ROOT);}
    private void load(TableView<Row> t,String sql){try{t.setItems(FXCollections.observableArrayList(Db.query(sql)));}catch(Exception e){error(e);}}
    private TextField field(Row r,String key){TextField f=new TextField(r==null?"":r.get(key));return f;}
    private Button btn(String text,String style){Button b=new Button(text);b.getStyleClass().add(style);return b;}
    private Dialog<ButtonType> dialog(String title){Dialog<ButtonType>d=new Dialog<>();d.setTitle(title);d.getDialogPane().getStylesheets().add(css());d.getDialogPane().getStyleClass().add("dialog-pane");d.getDialogPane().setPrefWidth(460);return d;}
    private VBox form(Object...pairs){VBox v=new VBox(8);v.setPadding(new Insets(12));for(int i=0;i<pairs.length;i+=2){Label l=new Label(String.valueOf(pairs[i]));Node n=(Node)pairs[i+1];n.setStyle("-fx-pref-width:360px;");v.getChildren().addAll(l,n);}return v;}
    private void run(String sql,Object arg,Runnable done){try{Db.exec(sql,arg);done.run();}catch(Exception e){error(e);}}
    private void error(Exception e){alert("Action could not be completed",e.getMessage()==null?"Unexpected error":e.getMessage());}
    private void alert(String title,String msg){Alert a=new Alert(Alert.AlertType.INFORMATION);a.setTitle(title);a.setHeaderText(title);a.setContentText(msg);a.showAndWait();}
    private int qCount(String sql){try{return Integer.parseInt(Db.scalar(sql));}catch(Exception e){return 0;}}
    private double qDouble(String sql){try{return Double.parseDouble(Db.scalar(sql));}catch(Exception e){return 0;}}
    private String money(double n){return String.format(Locale.US,"PKR %,.2f",n);}
    public static void main(String[] args){launch(args);}

    // Small row abstraction keeps the table renderer reusable.
    public static class Row {
        private final Map<String,String> data;
        public Row(Map<String,String>d){data=d;}
        public String get(String k){return data.getOrDefault(k,"");}
        public int integer(String k){return Integer.parseInt(get(k));}
        public BigDecimal decimal(String k){return new BigDecimal(get(k));}
    }
    static final class User {final String name,role;User(String n,String r){name=n;role=r;}}
    static final class Db {
        static final String URL=System.getenv().getOrDefault("STAYEASE_DB_URL","jdbc:mysql://localhost:3306/stayease_db?serverTimezone=UTC");
        static final String USER=System.getenv().getOrDefault("STAYEASE_DB_USER","root"),PASS=System.getenv().getOrDefault("STAYEASE_DB_PASSWORD","");
        static Connection c()throws SQLException{return DriverManager.getConnection(URL,USER,PASS);}
        static void init(){
            String[] ddl={
             "CREATE DATABASE IF NOT EXISTS stayease_db",
             "CREATE TABLE IF NOT EXISTS users(user_id INT AUTO_INCREMENT PRIMARY KEY,full_name VARCHAR(100) NOT NULL,email VARCHAR(120) UNIQUE NOT NULL,password_hash VARCHAR(100) NOT NULL,role ENUM('ADMIN','RECEPTIONIST') NOT NULL,active BOOLEAN DEFAULT TRUE)",
             "CREATE TABLE IF NOT EXISTS guests(guest_id INT AUTO_INCREMENT PRIMARY KEY,full_name VARCHAR(100) NOT NULL,phone VARCHAR(30),email VARCHAR(120),address VARCHAR(255))",
             "CREATE TABLE IF NOT EXISTS rooms(room_id INT AUTO_INCREMENT PRIMARY KEY,room_number VARCHAR(12) UNIQUE NOT NULL,room_type ENUM('STANDARD','DELUXE','SUITE') NOT NULL,floor_no INT NOT NULL,price_per_night DECIMAL(10,2) NOT NULL,status ENUM('AVAILABLE','MAINTENANCE','INACTIVE') DEFAULT 'AVAILABLE')",
             "CREATE TABLE IF NOT EXISTS bookings(booking_id INT AUTO_INCREMENT PRIMARY KEY,booking_code VARCHAR(30) UNIQUE NOT NULL,guest_id INT NOT NULL,room_id INT NOT NULL,check_in DATE NOT NULL,check_out DATE NOT NULL,status ENUM('CONFIRMED','CHECKED_IN','CHECKED_OUT','CANCELLED') DEFAULT 'CONFIRMED',created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(guest_id) REFERENCES guests(guest_id),FOREIGN KEY(room_id) REFERENCES rooms(room_id),CHECK(check_out>check_in))",
             "CREATE TABLE IF NOT EXISTS payments(payment_id INT AUTO_INCREMENT PRIMARY KEY,booking_id INT NOT NULL,amount DECIMAL(10,2) NOT NULL,method ENUM('CASH','CARD','BANK_TRANSFER') NOT NULL,payment_status ENUM('PAID','REFUNDED') DEFAULT 'PAID',paid_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(booking_id) REFERENCES bookings(booking_id))",
             "CREATE TABLE IF NOT EXISTS invoices(invoice_id INT AUTO_INCREMENT PRIMARY KEY,booking_id INT UNIQUE NOT NULL,subtotal DECIMAL(10,2) NOT NULL,tax DECIMAL(10,2) NOT NULL,total DECIMAL(10,2) NOT NULL,issued_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(booking_id) REFERENCES bookings(booking_id))",
             "CREATE TABLE IF NOT EXISTS staff(staff_id INT AUTO_INCREMENT PRIMARY KEY,user_id INT UNIQUE,department VARCHAR(60),designation VARCHAR(60),FOREIGN KEY(user_id) REFERENCES users(user_id) ON DELETE SET NULL)",
             "CREATE TABLE IF NOT EXISTS services(service_id INT AUTO_INCREMENT PRIMARY KEY,service_name VARCHAR(100) NOT NULL,price DECIMAL(10,2) NOT NULL,active BOOLEAN DEFAULT TRUE)",
             "CREATE TABLE IF NOT EXISTS booking_services(booking_id INT NOT NULL,service_id INT NOT NULL,quantity INT DEFAULT 1,PRIMARY KEY(booking_id,service_id),FOREIGN KEY(booking_id) REFERENCES bookings(booking_id),FOREIGN KEY(service_id) REFERENCES services(service_id))"
            };
            try(Connection c=c();Statement s=c.createStatement()){s.executeUpdate(ddl[0]);s.execute("USE stayease_db");for(int i=1;i<ddl.length;i++)s.executeUpdate(ddl[i]);
             try(ResultSet r=s.executeQuery("SELECT COUNT(*) FROM users")){r.next();if(r.getInt(1)==0)s.executeUpdate("INSERT INTO users(full_name,email,password_hash,role) VALUES('StayEase Admin','admin@stayease.local','"+BCrypt.hashpw("Admin@123",BCrypt.gensalt(12))+"','ADMIN')");}
             try(ResultSet r=s.executeQuery("SELECT COUNT(*) FROM rooms")){r.next();if(r.getInt(1)==0)s.executeUpdate("INSERT INTO rooms(room_number,room_type,floor_no,price_per_night) VALUES('101','STANDARD',1,6500),('102','STANDARD',1,6500),('201','DELUXE',2,9500),('202','DELUXE',2,9500),('301','SUITE',3,15000)");}
            }catch(Exception e){System.err.println("Database initialization: "+e.getMessage());}
        }
        static User login(String email,String password)throws Exception{try(Connection c=c();PreparedStatement p=c.prepareStatement("SELECT full_name,role,password_hash FROM users WHERE email=? AND active=1")){p.setString(1,email);try(ResultSet r=p.executeQuery()){if(!r.next())return null;return BCrypt.checkpw(password,r.getString(3))?new User(r.getString(1),r.getString(2)):null;}}}
        static void exec(String sql,Object...args)throws SQLException{try(Connection c=c();PreparedStatement p=c.prepareStatement(sql)){for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);p.executeUpdate();}}
        static List<Row> query(String sql)throws SQLException{List<Row> out=new ArrayList<>();try(Connection c=c();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){ResultSetMetaData m=r.getMetaData();while(r.next()){Map<String,String>d=new LinkedHashMap<>();for(int i=1;i<=m.getColumnCount();i++)d.put(m.getColumnLabel(i),Objects.toString(r.getString(i),""));out.add(new Row(d));}}return out;}
        static Row one(String sql,Object...args)throws SQLException{try(Connection c=c();PreparedStatement p=c.prepareStatement(sql)){for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);try(ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("Record not found.");Map<String,String>d=new LinkedHashMap<>();ResultSetMetaData m=r.getMetaData();for(int i=1;i<=m.getColumnCount();i++)d.put(m.getColumnLabel(i),Objects.toString(r.getString(i),""));return new Row(d);}}}
        static String scalar(String sql)throws SQLException{try(Connection c=c();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){r.next();return r.getString(1);}}
        static String createBooking(int guest,int room,LocalDate in,LocalDate out)throws SQLException{
            if(in==null||out==null||!out.isAfter(in))throw new IllegalArgumentException("Check-out must be after check-in.");
            try(Connection c=c()){c.setAutoCommit(false);try{
                try(PreparedStatement p=c.prepareStatement("SELECT status FROM rooms WHERE room_id=? FOR UPDATE")){p.setInt(1,room);try(ResultSet r=p.executeQuery()){if(!r.next()||!r.getString(1).equals("AVAILABLE"))throw new SQLException("Room is not active/available.");}}
                try(PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM bookings WHERE room_id=? AND status IN ('CONFIRMED','CHECKED_IN') AND check_in < ? AND check_out > ?")){p.setInt(1,room);p.setDate(2,java.sql.Date.valueOf(out));p.setDate(3,java.sql.Date.valueOf(in));try(ResultSet r=p.executeQuery()){r.next();if(r.getInt(1)>0)throw new SQLException("Room is already reserved for overlapping dates.");}}
                String code="SE-"+UUID.randomUUID().toString().substring(0,8).toUpperCase(Locale.ROOT);
                try(PreparedStatement p=c.prepareStatement("INSERT INTO bookings(booking_code,guest_id,room_id,check_in,check_out) VALUES(?,?,?,?,?)")){p.setString(1,code);p.setInt(2,guest);p.setInt(3,room);p.setDate(4,java.sql.Date.valueOf(in));p.setDate(5,java.sql.Date.valueOf(out));p.executeUpdate();}
                c.commit();return code;
            }catch(Exception e){c.rollback();if(e instanceof SQLException x)throw x;throw new SQLException(e);}}
        }
    }
}
