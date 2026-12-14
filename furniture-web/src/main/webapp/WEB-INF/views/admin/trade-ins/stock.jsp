<%-- Kho đồ cũ (F13 – Phạm Nhựt Gia Huy): chờ kiểm tra, đã thu, tái chế / thanh lý, trả khách. Tách hẳn khỏi tồn kho hàng mới. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/tradein.css?v=1" rel="stylesheet">
    <title><fmt:message key="tradein.stock.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="tradein.stock.title" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="tradein.stock.title"/></h1></div>
            </div>

            <div class="card">
                <nav class="tabs">
                    <a class="tab ${empty status ? 'on' : ''}" href="${ctx}/admin/trade-ins/stock"><fmt:message key="warranty.admin.all"/><span class="c">${empty counts.ALL ? 0 : counts.ALL}</span></a>
                    <c:forEach var="s" items="${statuses}">
                        <a class="tab ${status == s ? 'on' : ''}" href="${ctx}/admin/trade-ins/stock?status=${s}"><fmt:message key="tradein.stock.status.${s}"/><span class="c">${empty counts[s] ? 0 : counts[s]}</span></a>
                    </c:forEach>
                </nav>

                <form class="toolbar" method="get" action="${ctx}/admin/trade-ins/stock" role="search">
                    <c:if test="${not empty status}"><input type="hidden" name="status" value="<c:out value='${status}'/>"></c:if>
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="tradein.stock.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='tradein.stock.search'/>" value="<c:out value='${q}'/>">
                    </label>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="tradein.col.code"/></th>
                            <th><fmt:message key="tradein.col.type"/></th>
                            <th><fmt:message key="tradein.col.grade"/></th>
                            <th><fmt:message key="tradein.col.cost"/></th>
                            <th><fmt:message key="tradein.col.disposal"/></th>
                            <th><fmt:message key="tradein.col.received"/></th>
                            <th><fmt:message key="tradein.col.closed"/></th>
                            <th><fmt:message key="tradein.col.status"/></th>
                            <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="i" items="${result.items}">
                            <tr>
                                <td><a class="mono u" href="${ctx}/admin/trade-ins/view?id=${i.request.id}"><c:out value="${i.request.code}"/></a></td>
                                <td><c:choose><c:when test="${not empty i.request.finalType}"><c:out value="${i.request.finalType.name}"/></c:when><c:otherwise>—</c:otherwise></c:choose></td>
                                <td>${empty i.request.finalGrade ? '—' : i.request.finalGrade}</td>
                                <td class="mono"><c:choose><c:when test="${not empty i.cost}"><fmt:formatNumber value="${i.cost}" maxFractionDigits="0"/></c:when><c:otherwise>—</c:otherwise></c:choose></td>
                                <td class="mono"><c:choose><c:when test="${not empty i.disposalPrice}"><fmt:formatNumber value="${i.disposalPrice}" maxFractionDigits="0"/></c:when><c:otherwise>—</c:otherwise></c:choose></td>
                                <td class="mono"><c:out value="${i.receivedAtText}"/></td>
                                <td class="mono"><c:out value="${i.closedAtText}"/></td>
                                <td><span class="st ${i.status == 'STORED' ? 'info' : i.status == 'CHECKING' ? 'warning' : ''}"><fmt:message key="tradein.stock.status.${i.status}"/></span></td>
                                <td>
                                    <c:if test="${i.status == 'STORED'}">
                                        <form action="${ctx}/admin/trade-ins/stock/dispose" method="post" class="ti-dispose">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${i.id}">
                                            <input type="hidden" name="status" value="<c:out value='${status}'/>">
                                            <select name="kind" class="inp" aria-label="<fmt:message key='tradein.stock.dispose'/>">
                                                <option value="RECYCLED"><fmt:message key="tradein.stock.recycle"/></option>
                                                <option value="LIQUIDATED"><fmt:message key="tradein.stock.liquidate"/></option>
                                            </select>
                                            <input type="text" name="price" class="inp" inputmode="numeric" maxlength="16" placeholder="<fmt:message key='tradein.stock.price'/>" aria-label="<fmt:message key='tradein.stock.price'/>">
                                            <input type="text" name="note" class="inp" maxlength="500" placeholder="<fmt:message key='tradein.field.note'/>" aria-label="<fmt:message key='tradein.field.note'/>">
                                            <button type="submit" class="btn" data-confirm="<fmt:message key='tradein.stock.confirm'><fmt:param value='${fn:escapeXml(i.request.code)}'/></fmt:message>" data-confirm-ok="<fmt:message key='tradein.stock.dispose'/>"><fmt:message key="tradein.stock.dispose"/></button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="9"><div class="empty"><b><fmt:message key="tradein.stock.empty"/></b></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/trade-ins/stock">
                    <c:param name="q" value="${q}"/>
                    <c:param name="status" value="${status}"/>
                </c:url>
                <%@ include file="/WEB-INF/views/admin/_pager.jspf" %>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
<script src="${ctx}/assets/js/tradein.js?v=1"></script>
</body>
</html>
