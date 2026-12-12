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
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div>
                    <h1><fmt:message key="dash.greeting"><fmt:param value="${fn:escapeXml(sessionScope.currentUser.fullName)}"/></fmt:message></h1>
                    <p><fmt:message key="dash.introBefore"/>&#32;<span class="sample" style="margin:0"><fmt:message key="dash.sampleData"/></span> <fmt:message key="dash.introAfter"/></p>
                </div>
                <div class="ph-act">
                    <div class="btn-group" role="group" aria-label="<fmt:message key='dash.timeRange'/>">
                        <button type="button" class="btn" data-seg><fmt:message key="dash.today"/></button>
                        <button type="button" class="btn" data-seg><fmt:message key="dash.7Days"/></button>
                        <button type="button" class="btn on" data-seg><fmt:message key="dash.30Days"/></button>
                        <button type="button" class="btn hide-s" data-seg><fmt:message key="dash.quarter"/></button>
                    </div>
                    <button type="button" class="btn hide-s js-coming-soon" data-feature="<fmt:message key='dash.exportOverviewReport'/>"><svg class="ic"><use href="#i-download"/></svg><fmt:message key="dash.exportReport"/></button>
                </div>
            </div>

            <%-- ===== 1. Chỉ số tài khoản (DỮ LIỆU THẬT từ UserService.stats()) =====
                 Chỉ ADMIN được xem dữ liệu người dùng; Servlet cũng chỉ nạp stats cho ADMIN. --%>
            <c:if test="${isAdmin}">
            <div class="grid g-4 mb">
                <div class="card kpi">
                    <div class="lbl"><svg class="ic sm"><use href="#i-users"/></svg><fmt:message key="dash.totalAccounts"/></div>
                    <div class="val">${stats.total}</div>
                    <span class="cmp"><fmt:message key="dash.allRoles"/></span>
                </div>
                <div class="card kpi">
                    <div class="lbl"><fmt:message key="common.customers"/></div>
                    <div class="val">${stats.CUSTOMER}</div>
                    <span class="cmp"><fmt:message key="dash.selfRegisteredCreatedBy"/></span>
                </div>
                <div class="card kpi">
                    <div class="lbl"><fmt:message key="dash.adminsStaff"/></div>
                    <div class="val">${stats.ADMIN + stats.STAFF}</div>
                    <span class="cmp"><fmt:message key="dash.adminStaffCount"><fmt:param value="${stats.ADMIN}"/><fmt:param value="${stats.STAFF}"/></fmt:message></span>
                </div>
                <div class="card kpi">
                    <div class="lbl"><fmt:message key="dash.locked"/></div>
                    <div class="val" style="${stats.LOCKED > 0 ? 'color:#b42f2f' : ''}">${stats.LOCKED}</div>
                    <span class="cmp"><fmt:message key="${stats.LOCKED > 0 ? 'dash.cannotSignIn' : 'dash.noLockedAccounts'}"/></span>
                </div>
            </div>
            </c:if>

            <%-- ===== 2. Doanh thu + việc cần xử lý (MẪU) ===== --%>
            <div class="grid g-32 mb">
                <div class="card">
                    <div class="card-h">
                        <div><h3><fmt:message key="dash.dailyRevenue"/>&#32;<span class="sample"><fmt:message key="dash.sampleData"/></span></h3><div class="sub"><fmt:message key="dash.millionWaitingOrdersModule"/></div></div>
                        <div class="legend"><span><i style="background:var(--accent)"></i><fmt:message key="dash.last30Days"/></span><span><i class="dash"></i><fmt:message key="dash.previous30Days"/></span></div>
                    </div>
                    <div class="card-b">
                        <div class="chart-wrap" id="revChart"><svg role="img" aria-label="<fmt:message key='dash.30DayRevenueChart'/>"></svg><div class="tip"></div></div>
                    </div>
                    <%-- Dữ liệu mẫu cho biểu đồ. Khi có module Đơn hàng: Servlet tạo JSON này từ CSDL. --%>
                    <script type="application/json" id="revData">
                        {"start":"2026-10-07",
                         "current":[38,42,35,51,47,62,71,44,39,48,55,58,66,80,49,46,52,60,57,69,88,54,50,61,63,72,76,95,68,74],
                         "previous":[32,36,30,41,38,50,58,37,35,40,44,47,52,63,41,39,43,48,46,55,70,45,42,49,51,58,60,74,55,59]}
                    </script>
                </div>

                <div class="card">
                    <div class="card-h" style="padding-bottom:12px"><h3><fmt:message key="dash.needsAttention"/></h3><span class="sample"><fmt:message key="dash.pendingModule"/></span></div>
                    <div class="todo">
                        <button type="button" class="js-coming-soon" data-feature="<fmt:message key='dash.ordersAwaitingConfirmation'/>"><span class="ico"><svg class="ic"><use href="#i-shopping-bag"/></svg></span><fmt:message key="dash.ordersAwaitingConfirmation"/><span class="n">—</span></button>
                        <button type="button" class="js-coming-soon" data-feature="<fmt:message key='dash.lowStock'/>"><span class="ico"><svg class="ic"><use href="#i-package"/></svg></span><fmt:message key="dash.itemsRunningLow"/><span class="n">—</span></button>
                        <button type="button" class="js-coming-soon" data-feature="<fmt:message key='common.businessQuotes'/>"><span class="ico"><svg class="ic"><use href="#i-briefcase-business"/></svg></span><fmt:message key="dash.newQuoteRequests"/><span class="n">—</span></button>
                        <button type="button" class="js-coming-soon" data-feature="<fmt:message key='dash.reviewsAwaitingApproval'/>"><span class="ico"><svg class="ic"><use href="#i-star"/></svg></span><fmt:message key="dash.reviewsAwaitingApproval"/><span class="n">—</span></button>
                        <%-- Ô tài khoản bị khóa: chỉ ADMIN --%>
                        <c:if test="${isAdmin}">
                        <c:choose>
                            <c:when test="${stats.LOCKED > 0}">
                                <a href="${ctx}/admin/users?status=LOCKED"><span class="ico"><svg class="ic"><use href="#i-lock"/></svg></span><fmt:message key="dash.lockedAccounts"/><span class="n">${stats.LOCKED}</span></a>
                            </c:when>
                            <c:otherwise>
                                <span style="display:flex;align-items:center;gap:10px;padding:10px 16px;border-top:1px solid var(--line-2)"><span class="ico"><svg class="ic"><use href="#i-lock"/></svg></span><fmt:message key="dash.lockedAccounts"/><span class="n" style="margin-left:auto;font-family:var(--mono)">${stats.LOCKED}</span></span>
                            </c:otherwise>
                        </c:choose>
                        </c:if>
                    </div>
                </div>
            </div>

            <%-- ===== 3. Tài khoản mới (THẬT, chỉ ADMIN) + cột phải =====
                 STAFF không có bảng tài khoản: 2 thẻ bên phải trải ra 2 cột (g-2) để lưới không bị trống. --%>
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

                <div class="${isAdmin ? '' : 'g-2'}" style="display:grid;gap:16px;align-content:start">
                    <div class="card">
                        <div class="card-h"><div><h3><fmt:message key="dash.revenueBySpace"/>&#32;<span class="sample"><fmt:message key="dash.sampleData"/></span></h3><div class="sub"><fmt:message key="dash.million"/></div></div></div>
                        <div class="card-b">
                            <div class="seg" role="img" aria-label="<fmt:message key='dash.spaceChartLabel'/>">
                                <div style="width:60%;background:var(--s1)" title="<fmt:message key='dash.spaceHomeTip'/>"></div>
                                <div style="width:26%;background:var(--s2)" title="<fmt:message key='dash.spaceOfficeTip'/>"></div>
                                <div style="width:14%;background:var(--s3)" title="<fmt:message key='dash.spaceRestaurantTip'/>"></div>
                            </div>
                            <div class="seg-legend">
                                <div><i style="background:var(--s1)"></i><span><fmt:message key="space.home"/></span><span class="mono">1.105</span><span class="muted mono" style="width:38px;text-align:right">60%</span></div>
                                <div><i style="background:var(--s2)"></i><span><fmt:message key="space.office"/></span><span class="mono">482</span><span class="muted mono" style="width:38px;text-align:right">26%</span></div>
                                <div><i style="background:var(--s3)"></i><span><fmt:message key="space.restaurant"/></span><span class="mono">260</span><span class="muted mono" style="width:38px;text-align:right">14%</span></div>
                            </div>
                        </div>
                    </div>
                    <div class="card">
                        <div class="card-h"><h3><fmt:message key="dash.quickActions"/></h3></div>
                        <div class="card-b" style="display:grid;gap:8px">
                            <c:if test="${isAdmin}"><a class="btn" href="${ctx}/admin/users/new"><svg class="ic"><use href="#i-user-plus"/></svg><fmt:message key="common.addUser"/></a></c:if>
                            <button type="button" class="btn js-coming-soon" data-feature="<fmt:message key='common.createStoreOrder'/>"><svg class="ic"><use href="#i-shopping-bag"/></svg><fmt:message key="common.createStoreOrder"/></button>
                            <button type="button" class="btn js-coming-soon" data-feature="<fmt:message key='common.addProduct'/>"><svg class="ic"><use href="#i-package"/></svg><fmt:message key="common.addProduct"/></button>
                            <button type="button" class="btn js-coming-soon" data-feature="<fmt:message key='common.newStockReceipt'/>"><svg class="ic"><use href="#i-warehouse"/></svg><fmt:message key="common.newStockReceipt"/></button>
                            <button type="button" class="btn js-coming-soon" data-feature="<fmt:message key='common.createCoupon'/>"><svg class="ic"><use href="#i-ticket-percent"/></svg><fmt:message key="common.createCoupon"/></button>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
