<%-- Chi tiết yêu cầu bảo hành của tôi (F12 – Nguyễn Ngọc Tường Vy). Khách chỉ hủy được khi còn NEW. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/warranty.css" rel="stylesheet">
    <title><c:out value="${claim.code}"/> · <fmt:message key="warranty.mine.nav"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head">
            <p class="small"><a class="u" href="${ctx}/account/warranty">← <fmt:message key="warranty.mine.nav"/></a></p>
            <h1 class="mono"><c:out value="${claim.code}"/></h1>
            <p class="grey"><fmt:message key="warranty.createdAt"/>&#32;<c:out value="${claim.createdAtText}"/></p>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <c:set var="st" value="${claim.status}"/>
        <article class="ord-card wc-${st}">
            <div class="ord-top">
                <b><fmt:message key="warranty.status"/></b>
                <span class="ord-flags"><span class="ord-st"><fmt:message key="warranty.status.${st}"/></span>
                    <span class="wc-tag ${claim.paid ? '' : 'free'}"><fmt:message key="${claim.paid ? 'warranty.paid' : 'warranty.free'}"/></span></span>
            </div>
            <c:if test="${st != 'REJECTED' and st != 'CANCELLED'}">
                <ol class="ord-steps" aria-label="<fmt:message key='warranty.status'/>">
                    <c:forEach var="step" items="${['NEW','ASSIGNED','IN_PROGRESS','DONE']}" varStatus="i">
                        <c:set var="reached" value="${i.index == 0 or (i.index == 1 and st != 'NEW') or (i.index == 2 and (st == 'IN_PROGRESS' or st == 'DONE')) or (i.index == 3 and st == 'DONE')}"/>
                        <li class="${reached ? 'done' : ''}"><fmt:message key="warranty.status.${step}"/></li>
                    </c:forEach>
                </ol>
            </c:if>
            <dl class="acc-facts">
                <div><dt><fmt:message key="warranty.type"/></dt><dd><fmt:message key="warranty.type.${claim.type}"/></dd></div>
                <div><dt><fmt:message key="warranty.product"/></dt><dd><c:out value="${claim.orderItem.productName}"/><c:if test="${not empty claim.orderItem.variantDesc}"> · <c:out value="${claim.orderItem.variantDesc}"/></c:if>
                    <br><a class="u small" href="${ctx}/account/orders/view?id=${claim.orderItem.order.id}"><c:out value="${claim.orderItem.order.code}"/></a></dd></div>
                <c:if test="${claim.orderItem.warrantyMonths > 0}"><div><dt><fmt:message key="warranty.admin.until"/></dt><dd><c:out value="${claim.orderItem.warrantyUntilText}"/></dd></div></c:if>
                <div><dt><fmt:message key="warranty.address"/></dt><dd><c:out value="${claim.serviceAddress}"/></dd></div>
                <c:if test="${not empty claim.preferredDate}"><div><dt><fmt:message key="warranty.preferredDate"/></dt><dd><c:out value="${claim.preferredDateText}"/></dd></div></c:if>
                <c:if test="${not empty claim.technician}"><div><dt><fmt:message key="warranty.technician"/></dt><dd><c:out value="${claim.technician.fullName}"/></dd></div></c:if>
                <c:if test="${not empty claim.scheduledAt}"><div><dt><fmt:message key="warranty.scheduledAt"/></dt><dd><c:out value="${claim.scheduledAtText}"/></dd></div></c:if>
                <c:if test="${claim.paid}"><div><dt><fmt:message key="warranty.fee"/></dt><dd><c:choose><c:when test="${st == 'DONE' or claim.fee.signum() > 0}"><fmt:formatNumber value="${claim.fee}" maxFractionDigits="0"/> ₫</c:when><c:otherwise><fmt:message key="warranty.feePending"/></c:otherwise></c:choose></dd></div></c:if>
                <c:if test="${not empty claim.resultNote}"><div><dt><fmt:message key="${st == 'REJECTED' ? 'warranty.admin.rejectReason' : 'warranty.resultNote'}"/></dt><dd class="wc-body"><c:out value="${claim.resultNote}"/></dd></div></c:if>
                <c:if test="${not empty claim.completedAt}"><div><dt><fmt:message key="warranty.completedAt"/></dt><dd><c:out value="${claim.completedAtText}"/></dd></div></c:if>
            </dl>

            <p><b><fmt:message key="warranty.description"/></b></p>
            <p class="wc-body"><c:out value="${claim.description}"/></p>
            <c:if test="${not empty claim.imageList}">
                <div class="wc-photos">
                    <c:forEach var="url" items="${claim.imageList}"><a href="${ctx}${url}" target="_blank" rel="noopener noreferrer"><img src="${ctx}${url}" alt=""></a></c:forEach>
                </div>
            </c:if>

            <c:if test="${st == 'NEW'}">
                <div class="ord-acts">
                    <form action="${ctx}/account/warranty/cancel" method="post" style="margin:0">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="id" value="${claim.id}">
                        <button type="submit" class="btn btn-line" data-confirm="<fmt:message key='warranty.confirm.cancel'><fmt:param value='${fn:escapeXml(claim.code)}'/></fmt:message>"><fmt:message key="warranty.action.cancel"/></button>
                    </form>
                </div>
            </c:if>
        </article>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
