<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><fmt:message key="dash.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="common.overview" var="crumb"/>
<c:set var="isAdmin" value="${sessionScope.currentUser.admin}"/>
<%-- 20/12 (@huy): ẩn thẻ, liên kết tới chức năng tài khoản không được cấp (can['MÃ'], xem Permission.java) --%>
<c:set var="can" value="${sessionScope.currentUser.can}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div>
                    <h1><fmt:message key="dash.greeting"><fmt:param value="${fn:escapeXml(sessionScope.currentUser.fullName)}"/></fmt:message></h1>
                    <p><fmt:message key="dash.intro"/></p>
                </div>
                <div class="ph-act">
                    <div class="btn-group" role="group" aria-label="<fmt:message key='dash.timeRange'/>">
                        <a class="btn ${dash.days == 7 ? 'on' : ''}" href="${ctx}/admin?days=7"><fmt:message key="dash.7Days"/></a>
                        <a class="btn ${dash.days == 30 ? 'on' : ''}" href="${ctx}/admin?days=30"><fmt:message key="dash.30Days"/></a>
                        <a class="btn ${dash.days == 365 ? 'on' : ''}" href="${ctx}/admin?days=365"><fmt:message key="dash.12Months"/></a>
                    </div>
                    <a class="btn hide-s" href="${ctx}/admin/dashboard/export?days=${dash.days}"><svg class="ic"><use href="#i-download"/></svg><fmt:message key="dash.exportReport"/></a>
                </div>
            </div>

            <%-- ===== 1. Bốn chỉ số chính (kỳ này so với kỳ liền trước) ===== --%>
            <div class="grid g-4 mb">
                <div class="card kpi">
                    <div class="lbl"><fmt:message key="dash.revenue"/></div>
                    <div class="val"><fmt:formatNumber value="${dash.revenue / 1000000}" maxFractionDigits="1"/><small><fmt:message key="dash.unitMillion"/></small></div>
                    <c:set var="deltaVal" value="${dash.revenueDelta}"/><%@ include file="/WEB-INF/views/admin/dashboard/_delta.jspf" %>
                </div>
                <div class="card kpi">
                    <div class="lbl"><fmt:message key="common.orders"/></div>
                    <div class="val">${dash.orders}</div>
                    <c:set var="deltaVal" value="${dash.ordersDelta}"/><%@ include file="/WEB-INF/views/admin/dashboard/_delta.jspf" %>
                </div>
                <div class="card kpi">
                    <div class="lbl"><fmt:message key="dash.newCustomers"/></div>
                    <div class="val">${dash.newCustomers}</div>
                    <c:set var="deltaVal" value="${dash.newCustomersDelta}"/><%@ include file="/WEB-INF/views/admin/dashboard/_delta.jspf" %>
                </div>
                <div class="card kpi">
                    <div class="lbl"><fmt:message key="dash.aiSessions"/></div>
                    <div class="val">${dash.aiSessions}</div>
                    <c:set var="deltaVal" value="${dash.aiSessionsDelta}"/><%@ include file="/WEB-INF/views/admin/dashboard/_delta.jspf" %>
                </div>
            </div>

            <%-- ===== 2. Biểu đồ doanh thu + đơn theo trạng thái ===== --%>
            <c:set var="mx" value="0"/>
            <c:forEach var="v" items="${dash.values}"><c:if test="${v > mx}"><c:set var="mx" value="${v}"/></c:if></c:forEach>
            <c:set var="slots" value="${fn:length(dash.values)}"/>
            <div class="grid g-32 mb">
                <div class="card">
                    <div class="card-h"><div><h3><fmt:message key="dash.revenue"/></h3><div class="sub"><fmt:message key="dash.revenueNote"/></div></div></div>
                    <div class="card-b">
                        <div class="dbars" role="img" aria-label="<fmt:message key='dash.revenue'/>">
                            <c:forEach var="v" items="${dash.values}" varStatus="vs">
                                <div class="dbar" title="${dash.labels[vs.index]}: <fmt:formatNumber value='${v}' maxFractionDigits='0'/> ₫">
                                    <i style="height:${mx > 0 ? v * 100 / mx : 0}%"></i>
                                    <span class="${slots > 12 && vs.index % 5 != 0 ? 'off' : ''}">${dash.labels[vs.index]}</span>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>

                <div class="card">
                    <div class="card-h"><div><h3><fmt:message key="dash.ordersByStatus"/></h3><div class="sub"><fmt:message key="dash.allTime"/></div></div></div>
                    <div class="card-b">
                        <c:set var="all" value="${empty orderCounts['ALL'] ? 0 : orderCounts['ALL']}"/>
                        <c:set var="acc" value="0"/>
                        <c:set var="grad" value=""/>
                        <c:forEach var="st" items="${['PENDING','CONFIRMED','SHIPPING','DELIVERED','CANCELLED']}" varStatus="ss">
                            <c:set var="n" value="${empty orderCounts[st] ? 0 : orderCounts[st]}"/>
                            <c:set var="from" value="${all > 0 ? acc * 100 / all : 0}"/>
                            <c:set var="acc" value="${acc + n}"/>
                            <c:set var="to" value="${all > 0 ? acc * 100 / all : 0}"/>
                            <c:set var="grad" value="${grad}${ss.first ? '' : ','} var(--st${ss.index + 1}) ${from}% ${to}%"/>
                        </c:forEach>
                        <c:set var="grad" value="${grad}, var(--line) ${all > 0 ? acc * 100 / all : 0}% 100%"/>
                        <div class="donut" style="background:conic-gradient(${grad})"><div><b>${all}</b><span><fmt:message key="dash.totalOrders"/></span></div></div>
                        <div class="seg-legend">
                            <c:forEach var="st" items="${['PENDING','CONFIRMED','SHIPPING','DELIVERED','CANCELLED']}" varStatus="ss">
                                <c:set var="n" value="${empty orderCounts[st] ? 0 : orderCounts[st]}"/>
                                <div><i style="background:var(--st${ss.index + 1})"></i><span><fmt:message key="order.status.${st}"/></span><span class="mono">${n}</span><span class="muted mono" style="width:38px;text-align:right"><fmt:formatNumber value="${all > 0 ? n * 100 / all : 0}" maxFractionDigits="0"/>%</span></div>
                            </c:forEach>
                        </div>
                    </div>
                </div>
            </div>

            <%-- ===== 3. Đơn gần đây + sắp hết hàng + việc cần xử lý ===== --%>
            <div class="grid ${can['ORDERS'] ? 'g-32' : ''} mb">
                <c:if test="${can['ORDERS']}">
                <div class="card">
                    <div class="card-h">
                        <h3><fmt:message key="dash.recentOrders"/></h3>
                        <div class="tabs-pill">
                            <a class="${empty recentStatus ? 'on' : ''}" href="${ctx}/admin?days=${dash.days}"><fmt:message key="users.all"/></a>
                            <c:forEach var="st" items="${['PENDING','SHIPPING','DELIVERED']}">
                                <a class="${recentStatus == st ? 'on' : ''}" href="${ctx}/admin?days=${dash.days}&amp;status=${st}"><fmt:message key="order.status.${st}"/></a>
                            </c:forEach>
                        </div>
                    </div>
                    <div class="tbl-wrap" style="margin-top:12px">
                        <table class="tbl">
                            <thead><tr><th><fmt:message key="order.code"/></th><th><fmt:message key="order.customer"/></th><th class="right"><fmt:message key="order.total"/></th><th><fmt:message key="common.status"/></th></tr></thead>
                            <tbody>
                            <c:forEach var="o" items="${recentOrders}">
                                <c:set var="stValue" value="${o.status}"/>
                                <%@ include file="/WEB-INF/views/admin/orders/_statusClass.jspf" %>
                                <tr>
                                    <td><b class="mono"><a href="${ctx}/admin/orders/view?id=${o.id}"><c:out value="${o.code}"/></a></b><span class="inv-sub"><c:out value="${o.createdAtText}"/></span></td>
                                    <td><c:out value="${o.receiverName}"/></td>
                                    <td class="right num"><fmt:formatNumber value="${o.total}" maxFractionDigits="0"/> ₫</td>
                                    <td><span class="st ${stCls}"><fmt:message key="order.status.${o.status}"/></span></td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty recentOrders}">
                                <tr><td colspan="4"><div class="empty"><b><fmt:message key="dash.noOrders"/></b></div></td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
                </c:if>

                <div style="display:grid;gap:16px;align-content:start">
                    <div class="card">
                        <div class="card-h" style="padding-bottom:12px"><h3><fmt:message key="dash.needsAttention"/></h3></div>
                        <div class="todo">
                            <c:if test="${can['ORDERS']}"><a href="${ctx}/admin/orders?status=PENDING"><span class="ico"><svg class="ic"><use href="#i-shopping-bag"/></svg></span><fmt:message key="dash.ordersAwaitingConfirmation"/><span class="n">${empty orderCounts['PENDING'] ? 0 : orderCounts['PENDING']}</span></a></c:if>
                            <c:if test="${can['PRODUCTS']}"><a href="${ctx}/admin/products"><span class="ico"><svg class="ic"><use href="#i-package"/></svg></span><fmt:message key="dash.itemsRunningLow"/><span class="n">${dash.lowStockCount}</span></a></c:if>
                            <c:if test="${can['QUOTES']}"><a href="${ctx}/admin/quotes?status=NEW"><span class="ico"><svg class="ic"><use href="#i-briefcase-business"/></svg></span><fmt:message key="dash.newQuoteRequests"/><span class="n">${newQuotes}</span></a></c:if>
                            <c:if test="${can['APPOINTMENTS']}"><a href="${ctx}/admin/appointments?status=PENDING"><span class="ico"><svg class="ic"><use href="#i-calendar"/></svg></span><fmt:message key="dash.pendingAppointments"/><span class="n">${pendingAppts}</span></a></c:if>
                            <c:if test="${can['WARRANTY']}"><a href="${ctx}/admin/warranty?status=NEW"><span class="ico"><svg class="ic"><use href="#i-shield-check"/></svg></span><fmt:message key="dash.newWarranty"/><span class="n">${newWarranty}</span></a></c:if>
                            <c:if test="${can['REVIEWS']}"><a href="${ctx}/admin/reviews"><span class="ico"><svg class="ic"><use href="#i-star"/></svg></span><fmt:message key="dash.newReviews"/><span class="n">${dash.newReviews}</span></a></c:if>
                            <c:if test="${isAdmin}">
                            <a href="${ctx}/admin/users?status=LOCKED"><span class="ico"><svg class="ic"><use href="#i-lock"/></svg></span><fmt:message key="dash.lockedAccounts"/><span class="n">${stats.LOCKED}</span></a>
                            </c:if>
                        </div>
                    </div>
                    <div class="card">
                        <div class="card-h"><h3><fmt:message key="dash.lowStockTitle"/></h3></div>
                        <div class="card-b" style="display:grid;gap:12px">
                            <c:forEach var="v" items="${dash.lowStock}">
                                <div class="lowrow"><div><span><c:out value="${v.product.name}"/></span><b><fmt:message key="dash.stockLeft"><fmt:param value="${v.stock}"/></fmt:message></b></div><div class="bar"><i style="width:${v.stock * 100 / 5}%"></i></div></div>
                            </c:forEach>
                            <c:if test="${empty dash.lowStock}"><span class="muted"><fmt:message key="dash.noLowStock"/></span></c:if>
                        </div>
                    </div>
                </div>
            </div>

            <%-- ===== 4. Tài khoản mới (chỉ ADMIN) + thao tác nhanh ===== --%>
            <div class="grid ${isAdmin ? 'g-32' : ''}">
                <c:if test="${isAdmin}">
                <div class="card">
                    <div class="card-h">
                        <h3><fmt:message key="dash.newestAccounts"/></h3>
                        <a class="btn sm" href="${ctx}/admin/users"><fmt:message key="dash.allUsers"/></a>
                    </div>
                    <div class="tbl-wrap" style="margin-top:12px">
                        <table class="tbl">
                            <thead><tr><th><fmt:message key="common.users"/></th><th>Email</th><th><fmt:message key="common.role"/></th><th><fmt:message key="common.status"/></th><th><fmt:message key="common.created"/></th></tr></thead>
                            <tbody>
                            <c:forEach var="u" items="${latestUsers}">
                                <tr class="${u.locked ? 'locked' : ''}">
                                    <td><div class="who-cell"><div class="av avc${u.id % 7}"><c:out value="${u.initials}"/></div><div><b><c:out value="${u.fullName}"/></b><span>@<c:out value="${u.username}"/></span></div></div></td>
                                    <td><c:out value="${u.email}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${u.role == 'ADMIN'}"><span class="tag dark"><fmt:message key="role.ADMIN.short"/></span></c:when>
                                            <c:when test="${u.role == 'STAFF'}"><span class="tag blue"><fmt:message key="role.STAFF.short"/></span></c:when>
                                            <c:otherwise><span class="tag"><fmt:message key="role.CUSTOMER.short"/></span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><span class="st ${u.locked ? 'critical' : 'good'}"><fmt:message key="${u.locked ? 'status.LOCKED.short' : 'status.ACTIVE.short'}"/></span></td>
                                    <td class="muted num"><c:out value="${u.createdAtText}"/></td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty latestUsers}">
                                <tr><td colspan="5"><div class="empty"><b><fmt:message key="dash.noAccountsYet"/></b><fmt:message key="dash.runFurnitureDbSql"/></div></td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
                </c:if>

                <c:if test="${isAdmin or can['PRODUCTS'] or can['STOCK_RECEIPTS'] or can['COUPONS']}">
                <div class="card">
                    <div class="card-h"><h3><fmt:message key="dash.quickActions"/></h3></div>
                    <div class="card-b" style="display:grid;gap:8px">
                        <c:if test="${isAdmin}"><a class="btn" href="${ctx}/admin/users/new"><svg class="ic"><use href="#i-user-plus"/></svg><fmt:message key="common.addUser"/></a></c:if>
                        <c:if test="${can['PRODUCTS']}"><a class="btn" href="${ctx}/admin/products/new"><svg class="ic"><use href="#i-package"/></svg><fmt:message key="common.addProduct"/></a></c:if>
                        <c:if test="${can['STOCK_RECEIPTS']}"><a class="btn" href="${ctx}/admin/stock-receipts/new"><svg class="ic"><use href="#i-warehouse"/></svg><fmt:message key="common.newStockReceipt"/></a></c:if>
                        <c:if test="${can['COUPONS']}"><a class="btn" href="${ctx}/admin/coupons/new"><svg class="ic"><use href="#i-ticket-percent"/></svg><fmt:message key="common.createCoupon"/></a></c:if>
                    </div>
                </div>
                </c:if>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
