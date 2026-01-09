<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ page import="com.grocery.model.GroceryItem" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Smart Grocery Tracker</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/index.css">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>

<body>

<header class="nav">
    <div class="brand">
        <div class="title">Smart Grocery Tracker</div>
    </div>
</header>

<main class="container">

<!-- ================= ADD / EDIT FORM ================= -->
<section class="card form-panel">

    <div class="panel-head">
        <h2>
            <c:choose>
                <c:when test="${editItem != null}">Edit Grocery Item</c:when>
                <c:otherwise>Add Grocery Item</c:otherwise>
            </c:choose>
        </h2>
    </div>

    <form action="grocery" method="post" class="form-grid">

        <input type="hidden" name="action"
               value="${editItem != null ? 'update' : 'add'}"/>

        <c:if test="${editItem != null}">
            <input type="hidden" name="id" value="${editItem.id}"/>
        </c:if>

        <div class="field">
            <input name="name" placeholder="Item Name"
                   value="${editItem.name}" required>

            <input type="number" name="qty" placeholder="Quantity"
                   value="${editItem.qty}" required>

            <input type="number" step="0.01" name="price" placeholder="Price"
                   value="${editItem.price}" required>
        </div>

        <div class="field">
            <label>Category</label>
            <select name="category" required>
                <c:set var="cat" value="${editItem.category}"/>
                <c:forEach var="c" items="${['Vegetables','Fruits','Dairy','Snacks','Electronics','Home Decor','Utensils','Cosmetics','Stationary & Accessories','Packed Items','Eatables','Others']}">
                    <option value="${c}" ${c == cat ? 'selected' : ''}>${c}</option>
                </c:forEach>
            </select>
        </div>

        <div class="field">
            <label>Expiry</label>
            <input type="date" name="expiry"
                   value="${editItem.expiry}" required>
        </div>

        <div class="action full-width">
            <button type="submit" class="btn primary">
                ${editItem != null ? 'Update Item' : 'Add Item'}
            </button>
        </div>

    </form>
</section>

<!-- ================= INVENTORY ================= -->
<section class="card list-panel">

    <div class="panel-head">
        <h2>Inventory</h2>
    </div>

    <div class="table-wrap">
        <table class="inventory-table">
            <thead>
            <tr>
                <th>Name</th>
                <th>Qty</th>
                <th>Price</th>
                <th>Total</th>
                <th>Category</th>
                <th>Expiry</th>
                <th>Action</th>
            </tr>
            </thead>

            <tbody>
            <c:forEach var="item" items="${list}">
                <tr>
                    <td>${item.name}</td>
                    <td>${item.qty}</td>
                    <td>₹${item.price}</td>
                    <td>₹${item.total}</td>
                    <td>${item.category}</td>
                    <td>${item.expiry}</td>
                    <td>
                        <a href="grocery?action=edit&id=${item.id}" class="action-btn edit">Edit</a>
                        <a href="grocery?action=delete&id=${item.id}" class="action-btn remove"
                           onclick="return confirm('Delete this item?')">Remove</a>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</section>

<!-- ================= SUMMARY ================= -->
<section class="card summary-panel">
    <h2>Budget Summary</h2>
    <div class="summary">
        <div class="stat">
            <span>Total Items:</span>
            <b>${totalItems}</b>
        </div>
        <div class="stat">
            <span>Total Spent:</span>
            <b>₹ ${totalSpent}</b>
        </div>
    </div>
</section>

<!-- ================= EXPIRING SOON ================= -->
<section class="card">
    <h2>Expiring Soon</h2>
    <ul class="shopping-list">
        <c:forEach var="item" items="${expiringSoonList}">
            <li>${item.name} (expires on ${item.expiry})</li>
        </c:forEach>
    </ul>
</section>

<!-- ================= PIE CHART ================= -->
<section class="card">
    <h2>Expense by Category</h2>
    <canvas id="categoryChart"></canvas>
</section>

</main>

<script>
    const labels = [];
    const values = [];

    <c:forEach var="e" items="${categoryTotals}">
        labels.push("${e.key}");
        values.push(${e.value});
    </c:forEach>

    if (labels.length > 0) {
        new Chart(document.getElementById("categoryChart"), {
            type: "pie",
            data: {
                labels: labels,
                datasets: [{
                    data: values
                }]
            }
        });
    }
</script>

</body>
</html>
