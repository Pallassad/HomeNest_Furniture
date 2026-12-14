<%-- Chi tiết yêu cầu thu cũ của tôi (F13 – Phạm Nhựt Gia Huy). Khách chỉ thao tác trên yêu cầu của mình (servlet lọc theo SESSION). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/review.css" rel="stylesheet">
    <link href="${ctx}/assets/css/warranty.css" rel="stylesheet">
    <link href="${ctx}/assets/css/tradein.css?v=1" rel="stylesheet">
    <title><c:out value="${tr.code}"/> · <fmt:message key="tradein.mine.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <c:set var="st" value="${tr.status}"/>
        <div class="acc-head">
            <p class="small"><a class="u" href="${ctx}/account/trade-ins">← <fmt:message key="tradein.mine.title"/></a></p>
            <h1 class="mono"><c:out value="${tr.code}"/></h1>
            <p class="grey"><fmt:message key="tradein.col.created"/>&#32;<c:out value="${tr.createdAtText}"/></p>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <article class="ord-card">
            <div class="ord-top">
                <b><fmt:message key="tradein.col.status"/></b>
                <span class="ord-flags"><%@ include file="/WEB-INF/views/tradein/_status.jspf" %></span>
            </div>
            <dl class="acc-facts">
                <div><dt><fmt:message key="tradein.field.method"/></dt><dd><fmt:message key="tradein.method.${tr.method}"/>:
                    <c:choose><c:when test="${tr.method == 'SHOWROOM'}"><c:out value="${tr.showroom.name}"/></c:when><c:otherwise><c:out value="${tr.pickupAddress}"/></c:otherwise></c:choose></dd></div>
                <div><dt><fmt:message key="tradein.field.phone"/></dt><dd><c:out value="${tr.phone}"/></dd></div>
                <c:if test="${not empty tr.scheduledAt and (st == 'SCHEDULED' or st == 'RECEIVED')}"><div><dt><fmt:message key="tradein.admin.schedule"/></dt><dd><fmt:message key="tradein.view.schedule"><fmt:param value="${tr.scheduledAtText}"/></fmt:message></dd></div></c:if>
                <c:if test="${tr.classified}">
                    <div><dt><fmt:message key="tradein.field.type"/></dt><dd><c:out value="${tr.type.name}"/></dd></div>
                    <div><dt><fmt:message key="tradein.field.grade"/></dt><dd><span class="ti-g ti-g-${tr.grade}"><fmt:message key="tradein.grade.${tr.grade}"/></span>
                        <span class="grey small"><fmt:message key="${tr.classifiedBy == 'AI' ? 'tradein.view.byAi' : 'tradein.view.byCustomer'}"/></span></dd></div>
                    <c:if test="${not empty tr.aiNote}"><div><dt><fmt:message key="tradein.view.aiNote"/></dt><dd class="wc-body"><c:out value="${tr.aiNote}"/></dd></div></c:if>
                    <div><dt><fmt:message key="tradein.view.estimate"/></dt><dd><b><fmt:formatNumber value="${tr.estPrice}" maxFractionDigits="0"/> ₫</b><br><span class="grey small"><fmt:message key="tradein.view.estimateNote"/></span></dd></div>
                </c:if>
                <c:if test="${not empty tr.reason}"><div><dt><fmt:message key="tradein.field.reason"/></dt><dd class="wc-body"><c:out value="${tr.reason}"/></dd></div></c:if>
            </dl>

            <p><b><fmt:message key="tradein.field.description"/></b></p>
            <p class="wc-body"><c:out value="${tr.description}"/></p>
            <div class="wc-photos">
                <c:forEach var="url" items="${tr.imageList}"><a href="${ctx}${url}" target="_blank" rel="noopener noreferrer"><img src="${ctx}${url}" alt=""></a></c:forEach>
            </div>

            <c:if test="${not tr.classified and st == 'NEW'}">
                <form class="ti-box" action="${ctx}/account/trade-ins/classify" method="post">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="id" value="${tr.id}">
                    <p class="sum-err"><fmt:message key="tradein.view.aiFailed"/></p>
                    <select name="typeId" class="input" required aria-label="<fmt:message key='tradein.field.type'/>">
                        <option value=""><fmt:message key="tradein.field.type"/></option>
                        <c:forEach var="t" items="${types}"><option value="${t.id}"><c:out value="${t.name}"/></option></c:forEach>
                    </select>
                    <select name="grade" class="input" required aria-label="<fmt:message key='tradein.field.grade'/>">
                        <option value=""><fmt:message key="tradein.field.grade"/></option>
                        <c:forEach var="g" items="${['A','B','C','D']}"><option value="${g}"><fmt:message key="tradein.grade.${g}"/></option></c:forEach>
                    </select>
                    <%@ include file="/WEB-INF/views/tradein/_grades.jspf" %>
                    <button type="submit" class="btn btn-ink"><fmt:message key="tradein.view.classify"/></button>
                </form>
            </c:if>

            <c:if test="${not empty tr.finalType}">
                <div class="ti-box">
                    <b><fmt:message key="tradein.view.final"/></b>
                    <dl class="acc-facts">
                        <div><dt><fmt:message key="tradein.field.type"/></dt><dd><c:out value="${tr.finalType.name}"/></dd></div>
                        <div><dt><fmt:message key="tradein.field.grade"/></dt><dd><span class="ti-g ti-g-${tr.finalGrade}"><fmt:message key="tradein.grade.${tr.finalGrade}"/></span></dd></div>
                        <div><dt><fmt:message key="tradein.view.finalPrice"/></dt><dd><b class="ti-price"><fmt:formatNumber value="${tr.finalPrice}" maxFractionDigits="0"/> ₫</b></dd></div>
                        <c:if test="${not empty tr.inspectNote}"><div><dt><fmt:message key="tradein.field.note"/></dt><dd class="wc-body"><c:out value="${tr.inspectNote}"/></dd></div></c:if>
                    </dl>
                </div>
            </c:if>

            <c:if test="${st == 'OFFERED'}">
                <fmt:formatNumber var="priceTxt" value="${tr.finalPrice}" maxFractionDigits="0"/>
                <div class="ord-acts">
                    <form action="${ctx}/account/trade-ins/accept" method="post" style="margin:0">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="id" value="${tr.id}">
                        <input type="hidden" name="version" value="${tr.version}">
                        <button type="submit" class="btn btn-ink" data-confirm="<fmt:message key='${tr.finalPrice.signum() == 0 ? "tradein.view.acceptConfirmFree" : "tradein.view.acceptConfirm"}'><fmt:param value='${priceTxt} ₫'/></fmt:message>"><fmt:message key="tradein.view.accept"/></button>
                    </form>
                    <form action="${ctx}/account/trade-ins/decline" method="post" style="margin:0;display:flex;gap:8px">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="id" value="${tr.id}">
                        <input type="hidden" name="version" value="${tr.version}">
                        <input type="text" name="reason" maxlength="500" class="input" placeholder="<fmt:message key='tradein.field.reason'/>" aria-label="<fmt:message key='tradein.field.reason'/>">
                        <button type="submit" class="btn btn-line"><fmt:message key="tradein.view.decline"/></button>
                    </form>
                </div>
            </c:if>

            <c:if test="${st == 'COMPLETED'}">
                <c:choose>
                    <c:when test="${not empty tr.coupon}">
                        <div class="ti-box ti-coupon">
                            <b><fmt:message key="tradein.view.coupon"/></b>
                            <p><span class="ti-code mono" id="tiCode"><c:out value="${tr.coupon.code}"/></span>
                                <button type="button" class="btn btn-line" data-ti-copy="<c:out value='${tr.coupon.code}'/>" data-copied="<fmt:message key='tradein.view.copied'/>"><fmt:message key="tradein.view.copy"/></button></p>
                            <p class="small"><fmt:message key="tradein.view.couponUntil"><fmt:param value="${tr.coupon.endAtText}"/></fmt:message></p>
                            <p class="small grey"><fmt:message key="tradein.view.couponHint"/></p>
                            <a class="btn btn-ink" href="${ctx}/products"><fmt:message key="common.products"/></a>
                        </div>
                    </c:when>
                    <c:otherwise><div class="wc-until paid"><fmt:message key="tradein.view.freeRecycle"/></div></c:otherwise>
                </c:choose>
            </c:if>

            <c:if test="${tr.cancellable}">
                <div class="ord-acts">
                    <form action="${ctx}/account/trade-ins/cancel" method="post" style="margin:0;display:flex;gap:8px">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="id" value="${tr.id}">
                        <input type="text" name="reason" maxlength="500" class="input" placeholder="<fmt:message key='tradein.field.reason'/>" aria-label="<fmt:message key='tradein.field.reason'/>">
                        <button type="submit" class="btn btn-line" data-confirm="<fmt:message key='tradein.view.cancelConfirm'/>"><fmt:message key="tradein.view.cancel"/></button>
                    </form>
                </div>
            </c:if>
        </article>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/tradein.js?v=1"></script>
</body>
</html>
