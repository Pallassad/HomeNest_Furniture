<%-- Danh sách mã giảm giá (F5 – Nguyễn Sĩ Minh Nhật). STAFF xem; thêm, sửa, bật/tắt, xóa chỉ ADMIN.
     Mã đã được dùng hoặc gắn vào sự kiện thì EJB chỉ tắt, không xóa.
     10/12 (@huy): tên / mã người dùng nhập trong fmt:param bọc fn:escapeXml (chống XSS). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="coupon.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="common.coupons" var="crumb"/>
<c:set var="isAdmin" value="${sessionScope.currentUser.admin}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="common.coupons"/></h1><p><fmt:message key="coupon.admin.intro"/></p></div>
                <c:if test="${isAdmin}">
                    <div class="ph-act">
                        <a class="btn pri" href="${ctx}/admin/coupons/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="coupon.admin.add"/></a>
                    </div>
                </c:if>
            </div>

            <div class="card">
                <nav class="tabs" aria-label="<fmt:message key='users.quickFilters'/>">
                    <a class="tab ${empty stateFilter ? 'on' : ''}" href="${ctx}/admin/coupons"><fmt:message key="users.all"/><span class="c">${counts.ALL}</span></a>
                    <c:forEach var="st" items="${['RUNNING','UPCOMING','EXPIRED','OFF']}">
                        <a class="tab ${stateFilter == st ? 'on' : ''}" href="${ctx}/admin/coupons?state=${st}"><fmt:message key="coupon.state.${st}"/><span class="c">${counts[st]}</span></a>
                    </c:forEach>
                </nav>

                <form class="toolbar" method="get" action="${ctx}/admin/coupons" role="search">
                    <c:if test="${not empty stateFilter}"><input type="hidden" name="state" value="<c:out value='${stateFilter}'/>"></c:if>
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="coupon.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='coupon.admin.searchPlaceholder'/>" value="<c:out value='${q}'/>">
                    </label>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${not empty q}"><a class="btn ghost" href="${ctx}/admin/coupons${empty stateFilter ? '' : '?state='.concat(stateFilter)}"><fmt:message key="users.clearFilters"/></a></c:if>
                    <span class="sp"></span>
                    <span class="muted hide-s"><fmt:message key="users.resultCount"><fmt:param value="${result.total}"/></fmt:message></span>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="coupon.code"/></th>
                            <th><fmt:message key="coupon.discount"/></th>
                            <th class="right"><fmt:message key="coupon.minOrder"/></th>
                            <th><fmt:message key="coupon.period"/></th>
                            <th class="right"><fmt:message key="coupon.used"/></th>
                            <th><fmt:message key="common.status"/></th>
                            <c:if test="${isAdmin}"><th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th></c:if>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="c" items="${result.items}">
                            <c:set var="state" value="${c.state}"/>
                            <tr class="${state == 'OFF' ? 'locked' : ''}">
                                <td>
                                    <b class="mono"><c:choose><c:when test="${isAdmin}"><a href="${ctx}/admin/coupons/edit?id=${c.id}"><c:out value="${c.code}"/></a></c:when><c:otherwise><c:out value="${c.code}"/></c:otherwise></c:choose></b>
                                    <c:if test="${not empty c.description}"><span class="inv-sub"><c:out value="${c.description}"/></span></c:if>
                                    <c:if test="${not empty c.user}"><span class="inv-sub"><fmt:message key="coupon.ownerOnly"><fmt:param value="${fn:escapeXml(c.user.username)}"/></fmt:message></span></c:if>
                                </td>
                                <td class="num">
                                    <c:choose>
                                        <c:when test="${c.percent}"><fmt:formatNumber value="${c.value}" maxFractionDigits="0"/>%
                                            <c:if test="${not empty c.maxDiscount}"><span class="inv-sub"><fmt:message key="coupon.maxShort"><fmt:param><fmt:formatNumber value="${c.maxDiscount}" maxFractionDigits="0"/></fmt:param></fmt:message></span></c:if></c:when>
                                        <c:otherwise><fmt:formatNumber value="${c.value}" maxFractionDigits="0"/> ₫</c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="right num"><fmt:formatNumber value="${c.minOrder}" maxFractionDigits="0"/> ₫</td>
                                <td class="num"><c:out value="${c.startAtText}"/><span class="inv-sub">→ <c:out value="${c.endAtText}"/></span></td>
                                <td class="right num">${c.usedCount} / ${c.usageLimit}</td>
                                <td><span class="st ${state == 'RUNNING' ? 'good' : state == 'UPCOMING' ? 'info' : state == 'OFF' ? 'serious' : 'warning'}"><fmt:message key="coupon.state.${state}"/></span></td>
                                <c:if test="${isAdmin}">
                                    <td class="act">
                                        <button type="button" class="row-btn" data-pop="cMenu${c.id}" aria-label="<fmt:message key='users.actionsFor'><fmt:param value='${fn:escapeXml(c.code)}'/></fmt:message>"><svg class="ic"><use href="#i-ellipsis"/></svg></button>
                                        <div class="pop" id="cMenu${c.id}">
                                            <a href="${ctx}/admin/coupons/edit?id=${c.id}"><svg class="ic"><use href="#i-pencil"/></svg><fmt:message key="product.admin.edit"/></a>
                                            <form action="${ctx}/admin/coupons/toggle" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${c.id}">
                                                <button type="submit"><svg class="ic"><use href="#i-${c.active ? 'lock' : 'lock-open'}"/></svg><fmt:message key="${c.active ? 'coupon.turnOff' : 'coupon.turnOn'}"/></button>
                                            </form>
                                            <hr>
                                            <form action="${ctx}/admin/coupons/delete" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${c.id}">
                                                <button type="submit" class="danger"
                                                        data-confirm="<fmt:message key='coupon.confirmDelete.title'><fmt:param value='${fn:escapeXml(c.code)}'/></fmt:message>|<fmt:message key='coupon.confirmDelete.msg'/>"
                                                        data-confirm-ok="<fmt:message key='catalog.delete'/>">
                                                    <svg class="ic"><use href="#i-x"/></svg><fmt:message key="catalog.delete"/>
                                                </button>
                                            </form>
                                        </div>
                                    </td>
                                </c:if>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="7"><div class="empty"><b><fmt:message key="coupon.admin.empty"/></b><c:if test="${isAdmin}"><a class="u" href="${ctx}/admin/coupons/new" style="color:var(--accent-ink)"><fmt:message key="coupon.admin.add"/></a></c:if></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/coupons">
                    <c:param name="q" value="${q}"/>
                    <c:param name="state" value="${stateFilter}"/>
                </c:url>
                <%@ include file="/WEB-INF/views/admin/_pager.jspf" %>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
