<%-- Khung giá thu cũ (F13 – Phạm Nhựt Gia Huy): STAFF chỉ xem, ADMIN thêm / sửa / bật tắt / xóa. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/tradein.css?v=1" rel="stylesheet">
    <title><fmt:message key="tradein.prices.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="tradein.prices.title" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="tradein.prices.title"/></h1></div>
                <div class="ph-act">
                    <c:if test="${sessionScope.currentUser.admin}"><a class="btn pri" href="${ctx}/admin/trade-ins/price-form"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="tradein.prices.add"/></a></c:if>
                </div>
            </div>
            <c:if test="${not sessionScope.currentUser.admin}"><p class="muted"><fmt:message key="tradein.prices.readOnly"/></p></c:if>

            <div class="card">
                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="tradein.prices.code"/></th>
                            <th><fmt:message key="tradein.prices.name"/></th>
                            <c:forEach var="g" items="${['A','B','C','D']}"><th class="num">${g}</th></c:forEach>
                            <th><fmt:message key="tradein.prices.sortOrder"/></th>
                            <th><fmt:message key="tradein.col.status"/></th>
                            <c:if test="${sessionScope.currentUser.admin}"><th></th></c:if>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="t" items="${types}">
                            <tr>
                                <td class="mono"><c:out value="${t.code}"/></td>
                                <td><c:out value="${t.name}"/></td>
                                <c:forEach var="g" items="${['A','B','C','D']}"><td class="num mono"><fmt:formatNumber value="${t.prices[g]}" maxFractionDigits="0"/></td></c:forEach>
                                <td>${t.sortOrder}</td>
                                <td><span class="st ${t.active ? 'good' : ''}"><fmt:message key="${t.active ? 'tradein.prices.on' : 'tradein.prices.off'}"/></span></td>
                                <c:if test="${sessionScope.currentUser.admin}">
                                    <td class="row-act">
                                        <a class="btn" href="${ctx}/admin/trade-ins/price-form?id=${t.id}"><svg class="ic"><use href="#i-pencil"/></svg><fmt:message key="tradein.prices.edit"/></a>
                                        <form action="${ctx}/admin/trade-ins/prices/toggle" method="post" style="display:inline">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${t.id}">
                                            <button type="submit" class="btn"><fmt:message key="${t.active ? 'tradein.prices.turnOff' : 'tradein.prices.turnOn'}"/></button>
                                        </form>
                                        <form action="${ctx}/admin/trade-ins/prices/delete" method="post" style="display:inline">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${t.id}">
                                            <button type="submit" class="btn danger" data-confirm="<fmt:message key='tradein.prices.confirmDelete'><fmt:param value='${fn:escapeXml(t.name)}'/></fmt:message>" data-confirm-ok="<fmt:message key='tradein.prices.delete'/>"><svg class="ic"><use href="#i-trash-2"/></svg><fmt:message key="tradein.prices.delete"/></button>
                                        </form>
                                    </td>
                                </c:if>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
<script src="${ctx}/assets/js/tradein.js?v=1"></script>
</body>
</html>
