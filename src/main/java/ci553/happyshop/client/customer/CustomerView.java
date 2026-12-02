package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;
import  ci553.happyshop.utility.UIStyle;
import ci553.happyshop.utility.WinPosManager;
import ci553.happyshop.utility.WindowBounds;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;

/**
 * The CustomerView is separated into two sections by a line :
 *
 * 1. Search Page – Always visible, allowing customers to browse and search for products.
 * 2. the second page – display either the Trolley Page or the Receipt Page
 *    depending on the current context. Only one of these is shown at a time.
 */

public class CustomerView  {
    public CustomerController cusController;

    private final int WIDTH = UIStyle.customerWinWidth;
    private final int HEIGHT = UIStyle.customerWinHeight;
    private final int COLUMN_WIDTH = WIDTH / 2 - 10;

    private HBox hbRoot; // Top-level layout manager
    private VBox vbTrolleyPage;  //vbTrolleyPage and vbReceiptPage will swap with each other when need
    private VBox vbReceiptPage;

    TextField tfId; //for user input on the search page. Made accessible so it can be accessed or modified by CustomerModel
    TextField tfKeyword; // part of the product description
                         // for user input on the search page.
                         // Optional extension: made accessible so it can be accessed by CustomerModel

    //four UI controls needs updating when program going on
    private ImageView ivProduct; //image area in searchPage
    private Label lbProductText;//product text info in searchPage
    private GridPane gridTrolley;
    private TextArea taTrolley; //in trolley Page
    private TextArea taReceipt;//in receipt page

    //trolley headers
    private final Label laHeaderID =new Label("ID");
    private final Label laHeaderName =new Label("Name");
    private final Label laHeaderQuantity =new Label("Quantity");
    private final Label laHeaderPrice =new Label("Price");

    // Holds a reference to this CustomerView window for future access and management
    // (e.g., positioning the removeProductNotifier when needed).
    private Stage viewWindow;

    public void start(Stage window) {
        VBox vbSearchPage = createSearchPage();
        vbTrolleyPage = CreateTrolleyPage();
        vbReceiptPage = createReceiptPage();

        // Create a divider line
        Line line = new Line(0, 0, 0, HEIGHT);
        line.setStrokeWidth(4);
        line.setStroke(Color.PINK);
        VBox lineContainer = new VBox(line);
        lineContainer.setPrefWidth(4); // Give it some space
        lineContainer.setAlignment(Pos.CENTER);

        hbRoot = new HBox(10, vbSearchPage, lineContainer, vbTrolleyPage); //initialize to show trolleyPage
        hbRoot.setAlignment(Pos.CENTER);
        hbRoot.setStyle(UIStyle.rootStyleGreen);

        Scene scene = new Scene(hbRoot, WIDTH, HEIGHT);
        window.setScene(scene);
        window.setTitle("🛒 HappyShop Standard Customer Client");
        WinPosManager.registerWindow(window,WIDTH,HEIGHT); //calculate position x and y for this window
        window.show();
        viewWindow=window;// Sets viewWindow to this window for future reference and management.
    }

    private VBox createSearchPage() {
        Label laPageTitle = new Label("🔍 Browse & Search Products 🔍");
        laPageTitle.setStyle(UIStyle.labelTitleStyle);

        Label laId = new Label("ID:" + " ".repeat(11));
        laId.setStyle(UIStyle.labelStyle);
        tfId = new TextField();
        tfId.setPromptText("eg. 0001");
        tfId.setStyle(UIStyle.customerTextFieldStyle);

        HBox hbId = new HBox(10, laId, tfId);

        Label laKeyword = new Label("Keyword:");
        laKeyword.setStyle(UIStyle.labelStyle);
        tfKeyword = new TextField();
        tfKeyword.setPromptText("Part of pro_desc (opt task)");
        tfKeyword.setStyle(UIStyle.customerTextFieldStyle);
        HBox hbName = new HBox(10, laKeyword, tfKeyword);

        Label laPlaceHolder = new Label(  " ".repeat(15)); //create left-side spacing so that this HBox aligns with others in the layout.
        Button btnSearch = new Button("Search");
        btnSearch.setStyle(UIStyle.buttonStyle);
        btnSearch.setOnAction(this::buttonClicked);
        Button btnAddToTrolley = new Button("Add to Trolley");
        btnAddToTrolley.setStyle(UIStyle.buttonStyle);
        btnAddToTrolley.setOnAction(this::buttonClicked);
        HBox hbBtns = new HBox(10, laPlaceHolder,btnSearch, btnAddToTrolley);

        ivProduct = new ImageView("imageHolder.jpg");
        ivProduct.setFitHeight(60);
        ivProduct.setFitWidth(60);
        ivProduct.setPreserveRatio(true); // Image keeps its original shape and fits inside 60×60
        ivProduct.setSmooth(true); //make it smooth and nice-looking

        lbProductText = new Label("Thank you for shopping with us.");
        lbProductText.setWrapText(true);
        lbProductText.setMinHeight(Label.USE_PREF_SIZE);  // Allow auto-resize
        lbProductText.setStyle(UIStyle.labelMulLineStyle);
        HBox hbSearchResult = new HBox(5, ivProduct, lbProductText);
        hbSearchResult.setAlignment(Pos.CENTER_LEFT);

        VBox vbSearchPage = new VBox(15, laPageTitle, hbId, hbName, hbBtns, hbSearchResult);
        vbSearchPage.setPrefWidth(COLUMN_WIDTH);
        vbSearchPage.setAlignment(Pos.TOP_CENTER);
        vbSearchPage.setStyle("-fx-padding: 15px;");

        return vbSearchPage;
    }

    private VBox CreateTrolleyPage() {
        Label laPageTitle = new Label("🛒🛒  Trolley 🛒🛒");
        laPageTitle.setStyle(UIStyle.labelTitleStyle);

        gridTrolley = new GridPane();
        gridTrolley.setHgap(2);
        gridTrolley.setVgap(0);
        gridTrolley.setPrefSize((double) WIDTH/2, HEIGHT-50);
        gridTrolley.setAlignment(Pos.TOP_CENTER);

        laHeaderID.setStyle(UIStyle.gridHeaderStyle);
        laHeaderID.setAlignment(Pos.CENTER);
        laHeaderID.setPrefWidth(45);
        laHeaderName.setStyle(UIStyle.gridHeaderStyle);
        laHeaderName.setAlignment(Pos.CENTER);
        laHeaderName.setPrefWidth(100);
        laHeaderQuantity.setStyle(UIStyle.gridHeaderStyle);
        laHeaderQuantity.setAlignment(Pos.CENTER);
        laHeaderQuantity.setPrefWidth(70);
        laHeaderPrice.setStyle(UIStyle.gridHeaderStyle);
        laHeaderPrice.setAlignment(Pos.CENTER);
        laHeaderPrice.setPrefWidth(65);
        gridTrolley.addRow(0,laHeaderID,laHeaderName,laHeaderQuantity,laHeaderPrice);

        taTrolley = new TextArea();
        taTrolley.setEditable(false);
        taTrolley.setPrefSize(WIDTH+10, HEIGHT-50);

        Button btnCancel = new Button("Cancel");
        btnCancel.setOnAction(this::buttonClicked);
        btnCancel.setStyle(UIStyle.buttonStyle);

        Button btnCheckout = new Button("Check Out");
        btnCheckout.setOnAction(this::buttonClicked);
        btnCheckout.setStyle(UIStyle.buttonStyle);

        HBox hbBtns = new HBox(10, btnCancel,btnCheckout);
        hbBtns.setStyle("-fx-padding: 15px;");
        hbBtns.setAlignment(Pos.CENTER);

        vbTrolleyPage = new VBox(15, laPageTitle, gridTrolley, hbBtns);
        vbTrolleyPage.setPrefWidth(COLUMN_WIDTH);
        vbTrolleyPage.setAlignment(Pos.TOP_CENTER);
        vbTrolleyPage.setStyle("-fx-padding: 15px;");
        return vbTrolleyPage;
    }

    private VBox createReceiptPage() {
        Label laPageTitle = new Label("Receipt");
        laPageTitle.setStyle(UIStyle.labelTitleStyle);

        taReceipt = new TextArea();
        taReceipt.setEditable(false);
        taReceipt.setPrefSize(WIDTH/2, HEIGHT-50);

        Button btnCloseReceipt = new Button("OK & Close"); //btn for closing receipt and showing trolley page
        btnCloseReceipt.setStyle(UIStyle.buttonStyle);

        btnCloseReceipt.setOnAction(this::buttonClicked);

        vbReceiptPage = new VBox(15, laPageTitle, taReceipt, btnCloseReceipt);
        vbReceiptPage.setPrefWidth(COLUMN_WIDTH);
        vbReceiptPage.setAlignment(Pos.TOP_CENTER);
        vbReceiptPage.setStyle(UIStyle.rootStyleYellow);
        return vbReceiptPage;
    }


    private void buttonClicked(ActionEvent event) {
        Button btn = (Button)event.getSource();
        String action = btn.getText();
        if(action.equals("Add to Trolley")){
            showTrolleyOrReceiptPage(vbTrolleyPage); //ensure trolleyPage shows if the last customer did not close their receiptPage
        }
        if(action.equals("OK & Close")){
            showTrolleyOrReceiptPage(vbTrolleyPage);
        }
        cusController.doAction(action);
    }


    public void update(String productImageName, String productTextInfo, ArrayList<Product> trolleyArray, String receipt) {
        ivProduct.setImage(new Image(productImageName));
        lbProductText.setText(productTextInfo);
        gridTrolley.getChildren().removeAll(gridTrolley.getChildren());
        gridTrolley.addRow(0,laHeaderID,laHeaderName,laHeaderQuantity,laHeaderPrice);
        int rowcount = 0;
        double IDWidth = 0;
        double nameWidth = 0;
        double priceWidth = 0;
        for (Product product : trolleyArray) {
            //style directives aren't applying maybe change to class and make new class everytime a label is needed.
            rowcount++;
            Label laID = new Label(product.getProductId());
            Label laName = new Label(product.getProductDescription());
            Label laPrice = new Label(getPriceLabel(product));

            Spinner<Integer> spQuantity =new Spinner<Integer>(0,Math.max(product.getStockQuantity(),product.getOrderedQuantity()),product.getOrderedQuantity());
            spQuantity.valueProperty().addListener(new ChangeListener<Integer>() {
                @Override
                public void changed(ObservableValue<? extends Integer> observable, Integer oldValue, Integer newValue) {
                    if (newValue == 0){
                        trolleyArray.remove(product);
                    } else {
                        product.setOrderedQuantity(newValue);
                    }
                    update(productImageName,productTextInfo,trolleyArray,receipt);
                }
            });
            spQuantity.setPrefWidth(70);
            spQuantity.setEditable(true);
            laID.setStyle(UIStyle.gridRowStyle);
            laID.setPrefWidth(45);
            laName.setStyle(UIStyle.gridRowStyle);
            laName.setPrefWidth(100);
            laPrice.setStyle(UIStyle.gridRowStyle);
            laPrice.setPrefWidth(65);
            //sets alternating background colour
            if (rowcount%2 == 1) {
                laID.setBackground(UIStyle.gridOddRowBackground);
                laName.setBackground(UIStyle.gridOddRowBackground);
                laPrice.setBackground(UIStyle.gridOddRowBackground);
                spQuantity.setBackground(UIStyle.gridOddRowBackground);
            }else {
                laID.setBackground(UIStyle.gridEvenRowBackground);
                laName.setBackground(UIStyle.gridEvenRowBackground);
                laPrice.setBackground(UIStyle.gridEvenRowBackground);
                spQuantity.setBackground(UIStyle.gridEvenRowBackground);
            }
            gridTrolley.addRow(gridTrolley.getRowCount(),laID,laName,spQuantity,laPrice);
        }
        if (!receipt.equals("")) {
            showTrolleyOrReceiptPage(vbReceiptPage);
            taReceipt.setText(receipt);
        }
    }

    private static String getPriceLabel(Product product) {
        String price = ""+(product.getUnitPrice()* product.getOrderedQuantity());
        int count = 0;
        for (char ch : price.toCharArray()) {
            if (ch == '.'){
                /*this is really dumb, but I can't figure out another way to make sure price always has 2
                numbers after the decimal point*/
                if (price.length() > count+3){
                    price=price.substring(0,count+3);
                } else if (price.length() == count+2) {
                    price=price+"0";
                } else if (price.length() == count+1) {
                    price=price+"00";
                }
                break;
            }
            else{
                count++;
            }
        }
        return price;
    }

    // Replaces the last child of hbRoot with the specified page.
    // the last child is either vbTrolleyPage or vbReceiptPage.
    private void showTrolleyOrReceiptPage(Node pageToShow) {
        int lastIndex = hbRoot.getChildren().size() - 1;
        if (lastIndex >= 0) {
            hbRoot.getChildren().set(lastIndex, pageToShow);
        }
    }

    WindowBounds getWindowBounds() {
        return new WindowBounds(viewWindow.getX(), viewWindow.getY(),
                  viewWindow.getWidth(), viewWindow.getHeight());
    }
}
