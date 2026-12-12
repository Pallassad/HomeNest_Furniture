<%-- Vùng giao hàng và phí giao (F7 – Nguyễn Sĩ Minh Nhật, UC27). STAFF xem; thêm, sửa, xóa chỉ ADMIN.
     10/12 (@huy): tên / mã người dùng nhập trong fmt:param bọc fn:escapeXml (chống XSS). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="shipping.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.shipping" var="crumb"/>
<c:set var="isAdmin" value="${sessionScope.currentUser.admin}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="nav.shipping"/></h1><p><fmt:message key="shipping.admin.intro"/></p></div>
                <c:if test="${isAdmin}">
                    <div class="ph-act">
                        <a class="btn pri" href="${ctx}/admin/shipping/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="shipping.admin.add"/></a>
                    </div>
                </c:if>
            </div>

            <c:if test="${not empty unassigned}">
                <div class="alert alert-warning" role="alert"><span>
                    <fmt:message key="shipping.admin.unassigned"><fmt:param value="${fn:length(unassigned)}"/></fmt:message>
                    <c:forEach var="p" items="${unassigned}" varStatus="st"><b><c:out value="${p}"/></b>${st.last ? '' : ', '}</c:forEach>
                </span></div>
            </c:if>

            <div class="card">
                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="shipping.zone"/></th>
                            <th class="right"><fmt:message key="shipping.fee"/></th>
                            <th class="right"><fmt:message key="shipping.freeShipMin"/></th>
                            <th><fmt:message key="shipping.provinces"/></th>
                            <c:if test="${isAdmin}"><th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th></c:if>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="z" items="${zones}">
                            <tr>
                                <td><b><c:choose><c:when test="${isAdmin}"><a href="${ctx}/admin/shipping/edit?id=${z.id}"><c:out value="${z.name}"/></a></c:when><c:otherwise><c:out value="${z.name}"/></c:otherwise></c:choose></b>
                                    <span class="inv-sub"><fmt:message key="shipping.provinceCount"><fmt:param value="${fn:length(z.provinces)}"/></fmt:message></span></td>
                                <td class="right num"><fmt:formatNumber value="${z.fee}" maxFractionDigits="0"/> ₫</td>
                                <td class="right num"><c:choose><c:when test="${empty z.freeShipMin}"><span class="muted">—</span></c:when><c:otherwise><fmt:formatNumber value="${z.freeShipMin}" maxFractionDigits="0"/> ₫</c:otherwise></c:choose></td>
                                <td class="wrap-cell"><c:forEach var="p" items="${z.provinces}" varStatus="st"><c:out value="${p.province}"/>${st.last ? '' : ', '}</c:forEach></td>
                                <c:if test="${isAdmin}">
                                    <td class="act">
                                        <button type="button" class="row-btn" data-pop="zMenu${z.id}" aria-label="<fmt:message key='users.actionsFor'><fmt:param value='${fn:escapeXml(z.name)}'/></fmt:message>"><svg class="ic"><use href="#i-ellipsis"/></svg></button>
                                        <div class="pop" id="zMenu${z.id}">
                                            <a href="${ctx}/admin/shipping/edit?id=${z.id}"><svg class="ic"><use href="#i-pencil"/></svg><fmt:message key="product.admin.edit"/></a>
                                            <hr>
                                            <form action="${ctx}/admin/shipping/delete" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${z.id}">
                                                <button type="submit" class="danger"
                                                        data-confirm="<fmt:message key='shipping.confirmDelete.title'><fmt:param value='${fn:escapeXml(z.name)}'/></fmt:message>|<fmt:message key='shipping.confirmDelete.msg'/>"
                                                        data-confirm-ok="<fmt:message key='catalog.delete'/>">
                                                    <svg class="ic"><use href="#i-x"/></svg><fmt:message key="catalog.delete"/>
                                                </button>
                                            </form>
                                        </div>
                                    </td>
                                </c:if>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty zones}">
                            <tr><td colspan="5"><div class="empty"><b><fmt:message key="shipping.admin.empty"/></b><c:if test="${isAdmin}"><a class="u" href="${ctx}/admin/shipping/new" style="color:var(--accent-ink)"><fmt:message key="shipping.admin.add"/></a></c:if></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
