<%-- Chi tiết hợp đồng thuê (Nguyễn Sĩ Minh Nhật). Nút đổi trạng thái theo bước:
     PENDING: xác nhận (giữ đồ) / hủy · CONFIRMED: đã giao / hủy · RENTING: khách trả đồ · RETURNING: nhận đồ về (phí hư hỏng). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><c:out value="${rental.code}"/> · <fmt:message key="nav.rentals"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.rentals" var="crumb"/>
<c:set var="crumbHref" value="/admin/rentals"/>
<c:set var="crumbSub" value="${rental.code}"/>
<c:set var="stValue" value="${rental.status}"/>
<%@ include file="/WEB-INF/views/admin/orders/_statusClass.jspf" %>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1 class="mono"><c:out value="${rental.code}"/></h1>
                    <div class="meta">
                        <span class="st ${stCls}"><fmt:message key="rental.status.${rental.status}"/></span>
                        <c:if test="${rental.overdue}"><span class="st critical"><fmt:message key="rental.status.OVERDUE"/></span></c:if>
                        <span><fmt:message key="rental.period"/>&#32;<b><c:out value="${rental.startDateText}"/> → <c:out value="${rental.endDateText}"/></b></span>
                        <c:if test="${not empty rental.deliveredAt}"><span><fmt:message key="order.deliveredAt"/>&#32;<b><c:out value="${rental.deliveredAtText}"/></b></span></c:if>
                        <c:if test="${not empty rental.returnedAt}"><span><fmt:message key="rental.returnedAt"/>&#32;<b><c:out value="${rental.returnedAtText}"/></b></span></c:if>
                    </div>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/rentals"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="showroom.form.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="grid g-32">
                <div class="card">
                    <div class="card-h"><h3><fmt:message key="order.items"/></h3></div>
                    <div class="tbl-wrap" style="margin-top:10px">
                        <table class="tbl">
                            <thead><tr>
                                <th>#</th><th>SKU</th><th><fmt:message key="receipt.variant"/></th>
                                <th class="right"><fmt:message key="receipt.qty"/></th>
                                <th class="right"><fmt:message key="rental.monthlyPrice"/></th>
                                <th class="right"><fmt:message key="rental.deposit"/></th>
                            </tr></thead>
                            <tbody>
                            <c:forEach var="it" items="${rental.items}" varStatus="st">
                                <tr>
                                    <td class="muted">${st.count}</td>
                                    <td class="mono"><c:out value="${it.sku}"/></td>
                                    <td><c:out value="${it.productName}"/><c:if test="${not empty it.variantDesc}"><span class="inv-sub"><c:out value="${it.variantDesc}"/></span></c:if></td>
                                    <td class="right num">${it.qty}</td>
                                    <td class="right num"><fmt:formatNumber value="${it.monthlyPrice}" maxFractionDigits="0"/></td>
                                    <td class="right num"><fmt:formatNumber value="${it.deposit}" maxFractionDigits="0"/></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-b">
                        <dl class="kv">
                            <dt><fmt:message key="rental.rentTotal"><fmt:param value="${rental.months}"/></fmt:message></dt><dd class="num"><fmt:formatNumber value="${rental.rentTotal}" maxFractionDigits="0"/> ₫</dd>
                            <dt><fmt:message key="rental.depositTotal"/></dt><dd class="num"><fmt:formatNumber value="${rental.depositTotal}" maxFractionDigits="0"/> ₫</dd>
                            <dt><fmt:message key="order.shippingFee"/><c:if test="${not empty rental.shippingZone}">&#32;(<c:out value="${rental.shippingZone.name}"/>)</c:if></dt><dd class="num"><fmt:formatNumber value="${rental.shippingFee}" maxFractionDigits="0"/> ₫</dd>
                            <dt><b><fmt:message key="rental.payOnDelivery"/></b></dt><dd class="num"><b><fmt:formatNumber value="${rental.total}" maxFractionDigits="0"/> ₫</b></dd>
                            <c:if test="${rental.status == 'RETURNED'}">
                                <dt><fmt:message key="rental.damageFee"/></dt><dd class="num"><fmt:formatNumber value="${rental.damageFee}" maxFractionDigits="0"/> ₫</dd>
                                <dt><b><fmt:message key="rental.depositRefund"/></b></dt><dd class="num"><b><fmt:formatNumber value="${rental.depositRefund}" maxFractionDigits="0"/> ₫</b></dd>
                            </c:if>
                        </dl>
                    </div>
                </div>

                <div>
                    <div class="card">
                        <div class="card-h"><h3><fmt:message key="order.delivery"/></h3></div>
                        <div class="card-b">
                            <dl class="kv">
                                <dt><fmt:message key="order.customer"/></dt>
                                <dd><b><c:out value="${rental.user.fullName}"/></b><span class="inv-sub"><c:out value="${rental.user.email}"/></span></dd>
                                <dt><fmt:message key="order.receiver"/></dt>
                                <dd><c:out value="${rental.receiverName}"/><span class="inv-sub mono"><c:out value="${rental.receiverPhone}"/></span></dd>
                                <dt><fmt:message key="order.address"/></dt>
                                <dd><c:out value="${rental.shippingAddress}"/><span class="inv-sub"><c:out value="${rental.province}"/></span></dd>
                                <c:if test="${not empty rental.note}"><dt><fmt:message key="receipt.note"/></dt><dd class="pre"><c:out value="${rental.note}"/></dd></c:if>
                                <c:if test="${not empty rental.cancelReason}"><dt><fmt:message key="order.cancelReason"/></dt><dd class="pre"><c:out value="${rental.cancelReason}"/></dd></c:if>
                            </dl>
                        </div>
                    </div>

                    <c:if test="${rental.status == 'PENDING' or rental.status == 'CONFIRMED' or rental.status == 'RENTING' or rental.status == 'RETURNING'}">
                        <div class="card" style="margin-top:16px">
                            <div class="card-h"><h3><fmt:message key="receipt.actions"/></h3></div>
                            <div class="card-b">
                                <c:choose>
                                    <c:when test="${rental.status == 'PENDING'}"><c:set var="nextAct" value="confirm"/><c:set var="nextIcon" value="check"/></c:when>
                                    <c:when test="${rental.status == 'CONFIRMED'}"><c:set var="nextAct" value="deliver"/><c:set var="nextIcon" value="truck"/></c:when>
                                    <c:when test="${rental.status == 'RENTING'}"><c:set var="nextAct" value="start-return"/><c:set var="nextIcon" value="refresh-cw"/></c:when>
                                    <c:otherwise><c:set var="nextAct" value="return"/><c:set var="nextIcon" value="warehouse"/></c:otherwise>
                                </c:choose>
                                <form action="${ctx}/admin/rentals/${nextAct}" method="post" class="inv-actions">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="id" value="${rental.id}">
                                    <c:if test="${nextAct == 'return'}">
                                        <label class="sr-only" for="damageFee"><fmt:message key="rental.damageFee"/></label>
                                        <input type="text" id="damageFee" name="damageFee" inputmode="numeric" maxlength="20" class="inp num" placeholder="<fmt:message key='rental.damagePlaceholder'/>">
                                    </c:if>
                                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-${nextIcon}"/></svg><fmt:message key="rental.action.${nextAct}"/></button>
                                </form>
                                <p class="muted" style="margin-bottom:0"><fmt:message key="rental.actionNote.${nextAct}"/></p>
                                <c:if test="${rental.status == 'PENDING' or rental.status == 'CONFIRMED'}">
                                    <form action="${ctx}/admin/rentals/cancel" method="post" style="margin-top:14px">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${rental.id}">
                                        <div class="fld">
                                            <label for="reason"><fmt:message key="order.cancelReason"/></label>
                                            <textarea id="reason" name="reason" maxlength="500" rows="2" class="inp" required></textarea>
                                        </div>
                                        <button type="submit" class="btn ghost" style="margin-top:8px"><svg class="ic"><use href="#i-x"/></svg><fmt:message key="rental.action.cancel"/></button>
                                    </form>
                                </c:if>
                            </div>
                        </div>
                    </c:if>
                </div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
