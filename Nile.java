/* Name: Usmaan Baig
Course: CNT 4714 – Spring 2025
Assignment title: Project 1 – An Event-driven Enterprise Simulation
Date: Sunday January 29, 2025
*/

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Stack;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class Nile {
    private static final int WINDOW_WIDTH = 1600; 
    private static final int WINDOW_HEIGHT = 800; 
    private static final int FIELD_WIDTH = 200;  
    private static final int AREA_WIDTH = 40;  

    private JFrame window = new JFrame("Nile.com"); // Window.
    private JPanel mainPanel = new JPanel(new GridLayout(3, 0)); // Main Panel, this will contain a top, central, and bottom panel.
    private JPanel topPanel = new JPanel(new GridLayout(4, 2)); // Contains the item ID, details, quantity, and subtotal fields.
    private JPanel centralPanel = new JPanel(); // Contains the cart items.
    private JPanel bottomPanel = new JPanel(new GridLayout(3, 2)); // Contains the buttons.

    private JTextField itemID = new JTextField(FIELD_WIDTH);
    private JTextField itemDetails = new JTextField(FIELD_WIDTH);
    private JTextField itemQuantity = new JTextField(FIELD_WIDTH);
    private JTextField subtotal = new JTextField(FIELD_WIDTH);

    private JTextField item_1 = new JTextField(FIELD_WIDTH); // These are the cart items/orders. They will be contained within an arraylist for easy access.
    private JTextField item_2 = new JTextField(FIELD_WIDTH);
    private JTextField item_3 = new JTextField(FIELD_WIDTH);
    private JTextField item_4 = new JTextField(FIELD_WIDTH);
    private JTextField item_5 = new JTextField(FIELD_WIDTH);

    private JButton searchItem = new JButton("Search Item"); // The buttons.
    private JButton deleteLastItem = new JButton("Delete last added item");
    private JButton clearItems = new JButton("Clear Cart");
    private JButton addItem = new JButton("Add item to cart");
    private JButton checkoutCart = new JButton("Checkout items");
    private JButton exitApp = new JButton("Exit");

    private JDialog invoice;
    JDialog warning;
    private JButton closeDialog = new JButton("OK");

    private ArrayList<String[]> inv = new ArrayList<>(); // Stores all of inventory.csv.
    private Float subtotalVal = new Float(0); // The subtotal value. Accounts for item quantity > 1 as well.
    private ArrayList<JTextField> cartItems = new ArrayList<>(); // The cart, stores items 1 through 5.
    private Stack<Float> subtotalStack = new Stack<Float>(); // Subtotal of all item/orders, neatly stored into a stack. Can pop to delete last added item's subtotal from total.

    // The quantity of each item is stored into a stack. When popping the last added item, we get its quantity as well. Important for correctly recalculating subtotal of all items.
    // An item/order object would've been better to keep track of such details, but due to time constraints, I stuck with this imperative approach over object-oriented.
    private Stack<Integer> quantityStack = new Stack<Integer>(); 
    private String[] det; // Itemd details of currently searched item.
    private Map<String, Integer> prevIDs = new HashMap<>(); // Used to keep track of item quantity. 

    private boolean done;
    
    public Nile() {
        window.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        itemDetails.setEditable(false);
        subtotal.setEditable(false);
        item_1.setEditable(false);
        item_2.setEditable(false);
        item_3.setEditable(false);
        item_4.setEditable(false);
        item_5.setEditable(false);

        topPanel.add(new JLabel("Enter item ID"));
        topPanel.add(itemID);
        topPanel.add(new JLabel("Enter item quantity"));
        topPanel.add(itemQuantity);
        topPanel.add(new JLabel("Item Details"));
        topPanel.add(itemDetails);
        topPanel.add(new JLabel("Subtotal"));
        topPanel.add(subtotal);

        centralPanel.setLayout(new BoxLayout(centralPanel, BoxLayout.Y_AXIS));
        cartItems.add(item_1);
        cartItems.add(item_2);
        cartItems.add(item_3);
        cartItems.add(item_4);
        cartItems.add(item_5);
        centralPanel.add(cartItems.get(0));
        centralPanel.add(cartItems.get(1));
        centralPanel.add(cartItems.get(2));
        centralPanel.add(cartItems.get(3));
        centralPanel.add(cartItems.get(4));
        
        bottomPanel.add(searchItem);
        bottomPanel.add(addItem);
        bottomPanel.add(deleteLastItem);
        bottomPanel.add(checkoutCart);
        bottomPanel.add(clearItems);
        bottomPanel.add(exitApp);

        deleteLastItem.setEnabled(false);
        checkoutCart.setEnabled(false);
        clearItems.setEnabled(false);
        addItem.setEnabled(false);
        
        mainPanel.add(topPanel);
        mainPanel.add(centralPanel);
        mainPanel.add(bottomPanel);
        
        window.getContentPane().add(mainPanel);
        //window.pack();
        window.setVisible(true);
        
        getInventory();
        doActions();

        done = false;
    }

    // Store all items from inventroy.csv for easier access.
    public void getInventory() {
        String line;
        String[] temp;

        try (BufferedReader br = new BufferedReader(new FileReader("inventory.csv"))) {
            while ((line = br.readLine()) != null) {
                temp = line.split(",");
                inv.add(temp);
            }
        } 
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Finds item by ID. If no item is found, return "-1". Otherwise sore and return each item detail into string array.
    public String[] findItem(String id) {
        String[] ret = new String[5];
        ret[0] = "-1";
        
        for (int i = 0; i < inv.size(); i++) {
            if (id.equals(inv.get(i)[0])) {
                ret[0] = inv.get(i)[0];
                ret[1] = inv.get(i)[1];
                ret[2] = inv.get(i)[2];
                ret[3] = inv.get(i)[3];
                ret[4] = inv.get(i)[4];
                return ret;
            }
        }
        return ret;
    }

    public Float calculateDiscount() {
        Float discount = new Float(0.000);
        Integer quantityReq = Integer.parseInt(itemQuantity.getText().replaceAll("\\s+",""));
        if (quantityReq > 4 && quantityReq < 10) discount = new Float(0.100);
        if (quantityReq > 9 && quantityReq < 15) discount = new Float(0.150);
        if (quantityReq > 14) discount = new Float(0.200);
        return discount;
    }

    // Calculate new subtotal. quantityReq refers to "quantity requested".
    public void addToSubtotal(Integer quantityReq) {
        Float val = Float.parseFloat(det[4]);
        val *= quantityReq;
        val = val - (val * calculateDiscount());

        subtotalStack.push(val);
        subtotalVal += val;
        subtotalVal = (float) Math.round(subtotalVal * 100) / 100;
        subtotal.setText(Float.toString(subtotalVal));
    }

    // Popping the stack equates to removing the last added subtotal to the total.
    public void deleteFromSubtotal() {
        Float val = subtotalStack.pop();
        subtotalVal -= val;
        subtotalVal = (float) Math.round(subtotalVal * 100) / 100;
        subtotal.setText(Float.toString(subtotalVal));
    }

    public void clearSubtotal() {
        subtotalStack.clear();
        subtotalVal = new Float(0);
        subtotal.setText("");
    }

    // Add the quantity of the last added item to the stack. It'll make adding back the quantity if deleted much easier.
    public void addToCartQuantity(Integer quantityReq) {
        quantityStack.push(quantityReq);
    }

    public Integer deleteFromCartQuantity() {
        return quantityStack.pop();
    }

    // Get the current number of items in cart.
    public Integer getNumItems() {
        Integer itemNums = new Integer(0);
        for (int i = 0; i < 5; i++) {
            if (!cartItems.get(i).getText().equals("")) {
                itemNums++;
            }
        }
        return itemNums;
    }
    
    // The buttons of my GUI.
    public void doActions() {
        // Search for an item with the inputted ID.
        searchItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addItem.setEnabled(true);
                String id = itemID.getText();

                if (id.equals("")) {
                    dialogWarning("Please input an item ID first!");
                    return;
                }
                if (itemQuantity.getText().equals("")) {
                    dialogWarning("Please input the desired quantity first!");
                    return;
                }

                det = findItem(id);
                if (det[0] == "-1") {
                    itemDetails.setText("N/A");
                    dialogWarning("Item not found.");
                    addItem.setEnabled(false);
                }
                else {
                    if (!prevIDs.containsKey(det[0])) { // If item ID (det[0]) is not already in map, we add it to the map with the item's current quantity (det[3]).
                        prevIDs.put(det[0], Integer.parseInt(det[3].replaceAll("\\s+","")));
                    }
                    itemDetails.setText(det[0] + ", " + det[1] + ", " + det[2] + ", " + det[3] + ", " + det[4] + ", Discount: " + 
                    new Float(Math.round(calculateDiscount() * 10000.00) / 100.00).toString() + "%" + " | In Stock:" + prevIDs.get(det[0]).toString());
                }
            }
        });

        // Add the item if found.
        addItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String id = itemID.getText();
                if (id.equals("")) {
                    dialogWarning("Please input an item ID first!");
                    return;
                }
                if (itemQuantity.getText().equals("")) {
                    dialogWarning("Please input the desired quantity first!");
                    return;
                }
                if (prevIDs.get(det[0]) < 1) { // Item is simply unavailable, i.e. its stock has hit 0.
                    dialogWarning("Item is currently unavaliable."); 
                    return;
                }

                // Get requested quantity.
                String item = itemDetails.getText();
                Integer quantityReq = Integer.parseInt(itemQuantity.getText());

                if (!item.equals("Item not found") && !item.equals("")) {

                    if (!prevIDs.containsKey(det[0])) {
                        prevIDs.put(det[0], Integer.parseInt(det[3].replaceAll("\\s+","")));
                    }

                    // If we added the item too many times and it is out of stock, we notify the user.
                    if (prevIDs.get(det[0]) - quantityReq < 0) {
                        dialogWarning("Quantity requested exceeds avaliable stock." + " Stock:" + prevIDs.get(det[0]));
                        return;
                    }

                    
                    // Find the next available space to add item to cart.
                    for (int i = 0; i < 5; i++) {
                        if (cartItems.get(i).getText().equals("")) {
                            cartItems.get(i).setText(item + " | QTY:" + quantityReq);
                            addToSubtotal(quantityReq);
                            addToCartQuantity(quantityReq);
                            
                            // Calculate new quantity for item if we sucessfully add the item with the desired quantity to cart.
                            int quantityStored = prevIDs.get(det[0]);
                            quantityStored -= quantityReq;
                            prevIDs.replace(det[0], quantityStored);
                            
                            searchItem.doClick();
                            deleteLastItem.setEnabled(true);
                            checkoutCart.setEnabled(true);
                            clearItems.setEnabled(true);
                            return;
                        }
                    }
                    dialogWarning("Cart is full!"); // If we go through the loop and couldn't add the item to cart, that means the cart is full.
                    addItem.setEnabled(false);
                    return;
                }
                dialogWarning("You have not searched any items to add!");
            }
        });

        // Delete last item.
        deleteLastItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addItem.setEnabled(true);

                for (int i = 4; i > -1; i--) {
                    if (!cartItems.get(i).getText().equals("")) {
                        // Get the quantity from the last item in the cart.
                        String itemID = cartItems.get(i).getText().split(",")[0];
                        int quantityStored = prevIDs.get(itemID); 

                        // We get the last previous quantity added to the stack which should be the qty of the last item added to the stack.
                        int quantityReq = deleteFromCartQuantity();
                        prevIDs.replace(itemID, quantityStored + quantityReq);
                        deleteFromSubtotal();
                        cartItems.get(i).setText("");
                        // Refresh the item details (specifically, the item's stock) by running searchItem again.
                        searchItem.doClick();

                        // If it turns out the last added item was the only item in cart, we do a half-reset of the GUI.
                        if (i == 0) {
                            deleteLastItem.setEnabled(false);
                            checkoutCart.setEnabled(false);
                            clearItems.setEnabled(false);
                            subtotal.setText("");
                        }
                        return;
                    }
                }
            }
        });

        checkoutCart.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Invoice dialog box
                invoice = new JDialog(window, "Invoice", true);
                invoice.setLayout(new BoxLayout(invoice.getContentPane(), BoxLayout.Y_AXIS));

                String currentDate = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date());
                JLabel dateLabel = new JLabel("Date of Transaction: " + currentDate);
                invoice.add(dateLabel);

                JLabel itemsNumLabel = new JLabel("Amount of items in cart: " + getNumItems().toString());
                invoice.add(itemsNumLabel);

                JLabel messageLabel;
                // Gather cart items and add them to the dialog box.
                for (int i = 0; i < 5; i++) {
                    if (!cartItems.get(i).getText().equals("")) {
                        String temp = cartItems.get(i).getText();
                        temp = "Item: " + (i + 1) + ". " + temp;
                        messageLabel = new JLabel(temp);
                        invoice.add(messageLabel);
                    }
                }

                // Calculate tax and total.
                JLabel subtotalInvoice = new JLabel("Total before tax: " + subtotalVal.toString());
                JLabel taxPercLabel = new JLabel("Tax: %6");
                Float taxVal = new Float(subtotalVal * 0.06);
                Float total = new Float(taxVal + subtotalVal);
                taxVal = (float) Math.round(taxVal * 100) / 100;
                total = (float) Math.round(total * 100) / 100;
                JLabel taxAmtLabel = new JLabel("Tax to be added: " + new Float(taxVal).toString());
                JLabel totalLabel = new JLabel("Total owed after tax: " + total.toString());

                invoice.add(subtotalInvoice);
                invoice.add(taxPercLabel);
                invoice.add(taxAmtLabel);
                invoice.add(totalLabel);
                JLabel goodbye = new JLabel("Thanks for shopping at Nile.com.");
                invoice.add(goodbye);

                Integer itemNums = getNumItems();
                String[] lines = new String[itemNums];
                for (int i = 0; i < itemNums; i++) {
                    lines[i] = cartItems.get(i).getText();
                }
                
                // Write to pre-existing csv file with date and time.
                currentDate = new SimpleDateFormat("ddMMyyyyHHmmss").format(new Date());
                try (FileWriter writer = new FileWriter("transaction.csv", true)) {
                    for (String str : lines) {
                        writer.write(currentDate + ", " + str + "\n"); 
                    }
                    writer.write("\n");
                } catch (IOException error) {
                    error.printStackTrace();
                }

                JButton closeInvoice = new JButton("OK");
                closeInvoice.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        invoice.dispose();
                    }
                });

                invoice.add(closeInvoice);
                searchItem.setEnabled(false);
                addItem.setEnabled(false);
                deleteLastItem.setEnabled(false);
                checkoutCart.setEnabled(false);
                done = true;

                invoice.setSize(600, 800);
                invoice.setVisible(true);
            }
        });

        clearItems.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // "If checkout has already occured, then restart app".
                if (done == true) {
                    window.dispose();
                    new Nile();
                }
                addItem.setEnabled(true);
                // We basically just run the deleteLastItem button until the cart is empty.
                Integer itemNums = getNumItems();
                for (int i = 0; i < itemNums; i++) {
                    deleteLastItem.doClick();
                }
                // Then we spiffy up the GUI and reset the buttons and text fields.
                searchItem.setEnabled(true);
                addItem.setEnabled(false);
                itemDetails.setText("");
                itemQuantity.setText("");
                itemID.setText("");
                subtotal.setText("");
            }
        });

        exitApp.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                window.dispose();
                System.out.println("Closing app...");
            }
        });

        closeDialog.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                warning.dispose();
            }
        });
    }

    public void dialogWarning(String message) {
        warning = new JDialog();
        warning.setLayout(new BoxLayout(warning.getContentPane(), BoxLayout.Y_AXIS));
        JLabel warningLabel = new JLabel(message);
        warning.add(warningLabel);
        warning.add(closeDialog);
        warning.setSize(600,200);
        warning.setVisible(true);
    }

    public static void main(String[] args) {
        Nile gui = new Nile();
    }
}