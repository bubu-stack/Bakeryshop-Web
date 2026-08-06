import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/myorders")
public class MyOrdersServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws IOException {

    HttpSession session = request.getSession(false);
    String email = (session == null) ? null : (String) session.getAttribute("userEmail");

    if (email == null || email.isBlank()) {
      response.sendRedirect("orderhistory.html");
      return;
    }

    response.sendRedirect("history?email=" + java.net.URLEncoder.encode(email, "UTF-8"));
  }
}