<%-- Sản phẩm cho thuê (Nguyễn Sĩ Minh Nhật): giá thuê / tháng, cọc, kho cho thuê từng biến thể.
     STAFF xem; thêm, sửa, mở/ngừng cho thuê chỉ ADMIN.
     10/12 (@huy): tên / mã người dùng nhập trong fmt:param bọc fn:escapeXml (chống XSS). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="rental.items.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.rentals" var="crumb"/>
<c:set var="crumbHref" value="/admin/rentals"/>
<fmt:message key="rental.items.title" var="crumbSub"/>
<c:set var="isAdmin" value="${sessionScope.currentUser.admin}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="rental.items.title"/></h1><p><fmt:message key="rental.items.intro"/></p></div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/rentals"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="rental.items.contracts"/></a>
                    <c:if test="${isAdmin}"><a class="btn pri" href="${ctx}/admin/rentals/items/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="rental.items.add"/></a></c:if>
                </div>
            </div>

            <div class="card">
                <form class="toolbar" method="get" action="${ctx}/admin/rentals/items" role="search">
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="rental.items.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='rental.items.search'/>" value="<c:out value='${q}'/>">
                    </label>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${not empty q}"><a class="btn ghost" href="${ctx}/admin/rentals/items"><fmt:message key="users.clearFilters"/></a></c:if>
                    <span class="sp"></span>
                    <span class="muted hide-s"><fmt:message key="users.resultCount"><fmt:param value="${result.total}"/></fmt:message></span>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="receipt.variant"/></th>
                            <th class="right"><fmt:message key="rental.monthlyPrice"/></th>
                            <th class="right"><fmt:message key="rental.deposit"/></th>
                            <th class="right"><fmt:message key="rental.minMonths"/></th>
                            <th class="right"><fmt:message key="rental.stock"/></th>
                            <th><fmt:message key="common.status"/></th>
                            <c:if test="${isAdmin}"><th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th></c:if>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="r" items="${result.items}">
                            <tr class="${r.active ? '' : 'locked'}">
                                <td><b><c:out value="${r.variant.product.name}"/></b><span class="inv-sub mono"><c:out value="${r.variant.sku}"/></span><c:if test="${not empty r.variant.label}"><span class="inv-sub"><c:out value="${r.variant.label}"/></span></c:if></td>
                                <td class="right num"><fmt:formatNumber value="${r.monthlyPrice}" maxFractionDigits="0"/> ₫</td>
                                <td class="right num"><fmt:formatNumber value="${r.deposit}" maxFractionDigits="0"/> ₫</td>
                                <td class="right num">${r.minMonths}</td>
                                <td class="right num">${r.availableQty} / ${r.totalQty}</td>
                                <td><span class="st ${r.active ? 'good' : 'warning'}"><fmt:message key="rental.item.${r.active ? 'on' : 'off'}"/></span></td>
                                <c:if test="${isAdmin}">
                                    <td class="act">
                                        <button type="button" class="row-btn" data-pop="rMenu${r.id}" aria-label="<fmt:message key='users.actionsFor'><fmt:param value='${fn:escapeXml(r.variant.sku)}'/></fmt:message>"><svg class="ic"><use href="#i-ellipsis"/></svg></button>
                                        <div class="pop" id="rMenu${r.id}">
                                            <a href="${ctx}/admin/rentals/items/edit?id=${r.id}"><svg class="ic"><use href="#i-pencil"/></svg><fmt:message key="product.admin.edit"/></a>
                                            <form action="${ctx}/admin/rentals/items/toggle" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${r.id}">
                                                <button type="submit"><svg class="ic"><use href="#i-${r.active ? 'lock' : 'lock-open'}"/></svg><fmt:message key="${r.active ? 'rental.item.turnOff' : 'rental.item.turnOn'}"/></button>
                                            </form>
                                        </div>
                                    </td>
                                </c:if>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="7"><div class="empty"><b><fmt:message key="rental.items.empty"/></b><c:if test="${isAdmin}"><a class="u" href="${ctx}/admin/rentals/items/new" style="color:var(--accent-ink)"><fmt:message key="rental.items.add"/></a></c:if></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/rentals/items">
                    <c:param name="q" value="${q}"/>
                </c:url>
                <%@ include file="/WEB-INF/views/admin/_pager.jspf" %>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
