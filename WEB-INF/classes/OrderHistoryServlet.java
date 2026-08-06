import java.io.*;
import java.sql.*;
import java.util.Properties;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/history")
public class OrderHistoryServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws IOException {

    response.setContentType("text/html; charset=UTF-8");
    PrintWriter out = response.getWriter();

    String email = request.getParameter("email");

    out.println("<!DOCTYPE html>");
    out.println("<html>");
    out.println("<head>");
    out.println("<meta charset='utf-8'>");
    out.println("<title>Order History</title>");
    out.println("<link rel='stylesheet' href='css/theme.css'>");
    out.println("</head>");
    out.println("<body>");
    out.println("<div class='page'>");
    out.println("<div class='card'>");

    if (email == null || email.trim().isEmpty()) {
      out.println("<h1>Order History</h1>");
      out.println("<div class='msg'>No email provided.</div>");
      out.println("<a class='link' href='orderhistory.html'>Back</a>");
      out.println("</div></div></body></html>");
      return;
    }

    out.println("<h1>Order History for " + escape(email) + "</h1>");

    String sql =
        "SELECT o.order_id, " +
        "       p.name AS product_name, " +
        "       oi.qty, " +
        "       oi.unit_price, " +
        "       (oi.qty * oi.unit_price) AS line_total " +
        "FROM customers c " +
        "JOIN orders o ON c.customer_id = o.customer_id " +
        "JOIN order_items oi ON o.order_id = oi.order_id " +
        "JOIN products p ON oi.product_id = p.id " +
        "WHERE c.email = ? " +
        "ORDER BY o.order_id DESC";

    int count = 0;

	/* ADD THIS PART HERE */
	try {
		Class.forName("com.mysql.cj.jdbc.Driver");
	} catch (ClassNotFoundException e) {
		out.println("<div class='msg'>MySQL JDBC Driver not found.</div>");
		return;
	}

    Properties config;
    try {
      config = DatabaseConfig.load(getServletContext());
    } catch (IOException e) {
      out.println("<div class='msg'>Configuration error: " + escape(e.getMessage()) + "</div>");
      return;
    }

    try (Connection conn = DriverManager.getConnection(
             config.getProperty("db.url"),
             config.getProperty("db.user"),
             config.getProperty("db.password"));
         PreparedStatement ps = conn.prepareStatement(sql)) {

      ps.setString(1, email.trim());
      ResultSet rs = ps.executeQuery();

      out.println("<div class='table-wrap'>");
      out.println("<table>");
      out.println("<thead>");
      out.println("<tr>");
      out.println("<th>Order ID</th>");
      out.println("<th>Product</th>");
      out.println("<th>Qty</th>");
      out.println("<th>Unit Price</th>");
      out.println("<th>Line Total</th>");
      out.println("</tr>");
      out.println("</thead>");
      out.println("<tbody>");

      while (rs.next()) {
        count++;
        int orderId = rs.getInt("order_id");
        String productName = rs.getString("product_name");
        int qty = rs.getInt("qty");
        double unitPrice = rs.getDouble("unit_price");
        double lineTotal = rs.getDouble("line_total");

        out.println("<tr>");
        out.println("<td>" + orderId + "</td>");
        out.println("<td>" + escape(productName) + "</td>");
        out.println("<td>" + qty + "</td>");
        out.println("<td>" + String.format("%.2f", unitPrice) + "</td>");
        out.println("<td>" + String.format("%.2f", lineTotal) + "</td>");
        out.println("</tr>");
      }

      out.println("</tbody>");
      out.println("</table>");
      out.println("</div>");

      if (count == 0) {
        out.println("<div class='msg'>No orders found for this email.</div>");
      }

    } catch (Exception e) {
      out.println("<div class='msg'>Database error: " + escape(e.getMessage()) + "</div>");
    }

    out.println("<a class='link' href='eshopquery.html'>Back</a>");
    out.println("</div>");
    out.println("</div>");
    out.println("</body>");
    out.println("</html>");
  }

  private static String escape(String s) {
    if (s == null) return "";
    return s.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
  }
}
