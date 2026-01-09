package com.grocery.servlet;

import com.grocery.dao.GroceryDAO;
import com.grocery.model.GroceryItem;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

@WebServlet("/grocery")
public class GroceryServlet extends HttpServlet {

    private GroceryDAO dao = new GroceryDAO();

    // ===================== POST (ADD / UPDATE) =====================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("add".equals(action)) {
            GroceryItem g = buildItemFromRequest(request);
            dao.addItem(g);
        }

        if ("update".equals(action)) {
            String idStr = request.getParameter("id");
            if (idStr != null && !idStr.isEmpty()) {
                GroceryItem g = buildItemFromRequest(request);
                g.setId(Integer.parseInt(idStr));
                dao.updateItem(g);
            }
        }

        // PRG pattern – clean UX
        response.sendRedirect("grocery");
    }

    // ===================== GET (VIEW / EDIT / DELETE) =====================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        String idStr = request.getParameter("id");

        if ("delete".equals(action)) {
            if (idStr != null && !idStr.isEmpty()) {
                dao.deleteItem(Integer.parseInt(idStr));
            }
            response.sendRedirect("grocery");
            return;
        }

        if ("edit".equals(action)) {
            if (idStr != null && !idStr.isEmpty()) {
                GroceryItem item = dao.getItemById(Integer.parseInt(idStr));
                request.setAttribute("editItem", item);
            }
        }

        loadDashboard(request);
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }

    // ===================== DASHBOARD DATA =====================
    private void loadDashboard(HttpServletRequest request) {

        List<GroceryItem> list = dao.getAllItems();

        int totalItems = 0;
        double totalSpent = 0;

        Map<String, Double> categoryTotals = new HashMap<>();
        List<GroceryItem> expiringSoonList = new ArrayList<>();

        LocalDate today = LocalDate.now();

        for (GroceryItem g : list) {

            totalItems += g.getQty();          // ✅ correct logic
            totalSpent += g.getTotal();

            categoryTotals.put(
                g.getCategory(),
                categoryTotals.getOrDefault(g.getCategory(), 0.0) + g.getTotal()
            );

            if (g.getExpiry() != null &&
                g.getExpiry().toLocalDate().isBefore(today.plusDays(3))) {
                expiringSoonList.add(g);
            }
        }

        // ✅ EXACTLY what JSP expects
        request.setAttribute("list", list);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("totalSpent", totalSpent);
        request.setAttribute("categoryTotals", categoryTotals); // 🔥 Map, not entrySet
        request.setAttribute("expiringSoonList", expiringSoonList);
    }

    // ===================== HELPER =====================
    private GroceryItem buildItemFromRequest(HttpServletRequest request) {

        GroceryItem g = new GroceryItem();

        g.setName(request.getParameter("name"));
        g.setQty(Integer.parseInt(request.getParameter("qty")));
        g.setPrice(Double.parseDouble(request.getParameter("price")));
        g.setCategory(request.getParameter("category"));
        g.setExpiry(Date.valueOf(request.getParameter("expiry")));

        return g;
    }
}
