import java.io.*;
import java.sql.*;
import java.util.Properties;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/order")
public class EshopOrderServlet extends HttpServlet {

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws IOException {

    response.setContentType("text/html; charset=UTF-8");
    PrintWriter out = response.getWriter();

    String custName  = request.getParameter("custName");
    String custEmail = request.getParameter("custEmail");
    String custPhone = request.getParameter("custPhone");

    // Save email into session for /myorders
    HttpSession session = request.getSession(true);
    session.setAttribute("userEmail", custEmail);

    String[] ids = request.getParameterValues("id");
    if (ids == null || ids.length == 0) {
      out.println("<!DOCTYPE html>");
      out.println("<html><head><meta charset='utf-8'><title>No Item Selected</title>");
      out.println("<link rel='stylesheet' href='css/theme.css'>");
      out.println("</head><body>");
      out.println("<div class='page'><div class='card'>");
      out.println("<h1>No item selected</h1>");
      out.println("<div class='msg'>Please choose at least one item before placing the order.</div>");
      out.println("<p><a class='link' href='eshopquery.html'>Back to shop</a></p>");
      out.println("</div></div></body></html>");
      return;
    }

    out.println("<!DOCTYPE html>");
    out.println("<html><head><meta charset='utf-8'><title>Order Confirmation</title>");
    out.println("<link rel='stylesheet' href='css/theme.css'>");
    out.println("</head><body>");
    out.println("<div class='page'><div class='card'>");
    out.println("<h1>Order Confirmation</h1>");

    Connection conn = null;

    try {
      Properties config = DatabaseConfig.load(getServletContext());
      Class.forName("com.mysql.cj.jdbc.Driver");
      conn = DriverManager.getConnection(
          config.getProperty("db.url"),
          config.getProperty("db.user"),
          config.getProperty("db.password")
      );
      conn.setAutoCommit(false);

      int customerId = findOrCreateCustomer(conn, custName, custEmail, custPhone);
      int orderId = createOrder(conn, customerId);

      out.println("<p><strong>Order ID:</strong> " + orderId + "</p>");
      out.println("<p><strong>Email:</strong> " + escape(custEmail) + "</p>");

      out.println("<div class='table-wrap'>");
      out.println("<table>");
      out.println("<thead>");
      out.println("<tr><th>Product</th><th>Qty</th><th>Unit Price</th><th>Line Total</th></tr>");
      out.println("</thead><tbody>");

      double grandTotal = 0.0;

      PreparedStatement psGet = conn.prepareStatement(
          "SELECT name, price, qty FROM products WHERE id=? FOR UPDATE"
      );
      PreparedStatement psUpdateStock = conn.prepareStatement(
          "UPDATE products SET qty = qty - ? WHERE id=?"
      );
      PreparedStatement psInsertItem = conn.prepareStatement(
          "INSERT INTO order_items(order_id, product_id, qty, unit_price) VALUES(?,?,?,?)"
      );

      for (String idStr : ids) {
        int pid = Integer.parseInt(idStr);
        String qtyParam = request.getParameter("qty_" + pid);

        int buyQty = 1;
        if (qtyParam != null && !qtyParam.isBlank()) {
          buyQty = Integer.parseInt(qtyParam);
        }

        psGet.setInt(1, pid);
        ResultSet rs = psGet.executeQuery();
        if (!rs.next()) continue;

        String name = rs.getString("name");
        double price = rs.getDouble("price");
        int stock = rs.getInt("qty");

        if (buyQty <= 0) buyQty = 1;
        if (buyQty > stock) buyQty = stock;

        // insert order item
        psInsertItem.setInt(1, orderId);
        psInsertItem.setInt(2, pid);
        psInsertItem.setInt(3, buyQty);
        psInsertItem.setDouble(4, price);
        psInsertItem.executeUpdate();

        // deduct stock
        psUpdateStock.setInt(1, buyQty);
        psUpdateStock.setInt(2, pid);
        psUpdateStock.executeUpdate();

        double lineTotal = buyQty * price;
        grandTotal += lineTotal;

        out.println("<tr>");
        out.println("<td>" + escape(name) + "</td>");
        out.println("<td>" + buyQty + "</td>");
        out.println("<td>" + String.format("%.2f", price) + "</td>");
        out.println("<td>" + String.format("%.2f", lineTotal) + "</td>");
        out.println("</tr>");
      }

      out.println("</tbody></table></div>");
      out.println("<p><strong>Total:</strong> " + String.format("%.2f", grandTotal) + "</p>");

      conn.commit();

    } catch (Exception e) {
      try {
        if (conn != null) conn.rollback();
      } catch (SQLException ex) {
        // ignore rollback error
      }
      out.println("<div class='msg'>Error: " + escape(e.getMessage()) + "</div>");
    } finally {
      try {
        if (conn != null) conn.close();
      } catch (SQLException e) {
        // ignore close error
      }
    }

    out.println("<p><a class='link' href='eshopquery.html'>Back to shop</a></p>");
    out.println("<p><a class='link' href='history?email=" + urlEncode(custEmail) + "'>View order history</a></p>");
    out.println("<p><a class='link' href='myorders'>My Order History</a></p>");
    out.println("</div></div></body></html>");
  }

  private int findOrCreateCustomer(Connection conn, String name, String email, String phone)
      throws SQLException {

    PreparedStatement psFind = conn.prepareStatement(
        "SELECT customer_id FROM customers WHERE email=?"
    );
    psFind.setString(1, email);
    ResultSet rs = psFind.executeQuery();

    if (rs.next()) {
      return rs.getInt("customer_id");
    }

    PreparedStatement psInsert = conn.prepareStatement(
        "INSERT INTO customers(name, email, phone) VALUES(?,?,?)",
        Statement.RETURN_GENERATED_KEYS
    );
    psInsert.setString(1, name);
    psInsert.setString(2, email);
    psInsert.setString(3, phone);
    psInsert.executeUpdate();

    ResultSet keys = psInsert.getGeneratedKeys();
    keys.next();
    return keys.getInt(1);
  }

  private int createOrder(Connection conn, int customerId) throws SQLException {
    PreparedStatement ps = conn.prepareStatement(
        "INSERT INTO orders(customer_id) VALUES(?)",
        Statement.RETURN_GENERATED_KEYS
    );
    ps.setInt(1, customerId);
    ps.executeUpdate();

    ResultSet keys = ps.getGeneratedKeys();
    keys.next();
    return keys.getInt(1);
  }

  private static String escape(String s) {
    if (s == null) return "";
    return s.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
  }

  private static String urlEncode(String s) {
    try {
      return java.net.URLEncoder.encode(s, "UTF-8");
    } catch (Exception e) {
      return s;
    }
  }
}
