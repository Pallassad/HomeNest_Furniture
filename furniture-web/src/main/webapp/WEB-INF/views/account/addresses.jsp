<%-- Sổ địa chỉ giao hàng: mặc định đứng đầu, tối đa ${maxAddresses} địa chỉ.
     Nút Xóa có data-confirm: home.js hỏi lại trước khi gửi. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="account.addresses.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head acc-head-row">
            <div>
                <h1><fmt:message key="account.addresses.heading"/></h1>
                <p class="grey"><fmt:message key="account.addresses.count"><fmt:param value="${fn:length(addresses)}"/><fmt:param value="${maxAddresses}"/></fmt:message></p>
            </div>
            <c:if test="${canAdd}">
                <a href="${ctx}/account/addresses/new" class="btn btn-ink"><fmt:message key="account.addresses.add"/></a>
            </c:if>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <c:if test="${not canAdd}">
            <div class="alert alert-info" role="status"><span><fmt:message key="error.address.limit"><fmt:param value="${maxAddresses}"/></fmt:message></span></div>
        </c:if>

        <c:choose>
            <c:when test="${empty addresses}">
                <div class="acc-empty">
                    <b><fmt:message key="account.addresses.empty"/></b>
                    <p class="grey"><fmt:message key="account.addresses.emptyHint"/></p>
                    <a href="${ctx}/account/addresses/new" class="btn btn-line"><fmt:message key="account.addresses.add"/></a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="addr-list">
                    <c:forEach var="a" items="${addresses}">
                        <article class="addr-card ${a.defaultAddress ? 'is-default' : ''}">
                            <div class="addr-top">
                                <b><c:out value="${a.receiver}"/></b>
                                <span class="grey"><c:out value="${a.phone}"/></span>
                                <c:if test="${a.defaultAddress}"><span class="badge"><fmt:message key="account.address.default"/></span></c:if>
                            </div>
                            <p class="addr-text"><c:out value="${a.fullText}"/></p>
                            <div class="addr-actions">
                                <a href="${ctx}/account/addresses/edit?id=${a.id}" class="u"><fmt:message key="account.address.edit"/></a>
                                <c:url var="gmaps" value="https://www.google.com/maps/search/"><c:param name="api" value="1"/><c:param name="query" value="${a.fullText}"/></c:url>
                                <a href="${gmaps}" class="u" target="_blank" rel="noopener noreferrer"><fmt:message key="account.address.openMaps"/></a>
                                <c:if test="${not a.defaultAddress}">
                                    <form action="${ctx}/account/addresses/default" method="post">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${a.id}">
                                        <button type="submit" class="u"><fmt:message key="account.address.makeDefault"/></button>
                                    </form>
                                </c:if>
                                <form action="${ctx}/account/addresses/delete" method="post">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="id" value="${a.id}">
                                    <button type="submit" class="u addr-del" data-confirm="<fmt:message key='account.address.confirmDelete'/>"><fmt:message key="account.address.delete"/></button>
                                </form>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
