<%-- Chi tiết đơn hàng (F6, F7 – Nguyễn Sĩ Minh Nhật). Nút đổi trạng thái chỉ hiện đúng bước kế tiếp:
     PENDING: xác nhận / hủy · CONFIRMED: giao (mã vận đơn) · SHIPPING: đã giao · RETURN_REQUESTED: đã nhận hàng trả. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><c:out value="${order.code}"/> · <fmt:message key="common.orders"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="common.orders" var="crumb"/>
<c:set var="crumbHref" value="/admin/orders"/>
<c:set var="crumbSub" value="${order.code}"/>
<c:set var="stValue" value="${order.status}"/>
<%@ include file="/WEB-INF/views/admin/orders/_statusClass.jspf" %>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1 class="mono"><c:out value="${order.code}"/></h1>
                    <div class="meta">
                        <span class="st ${stCls}"><fmt:message key="order.status.${order.status}"/></span>
                        <span><fmt:message key="order.createdAt"/>&#32;<b><c:out value="${order.createdAtText}"/></b></span>
                        <c:if test="${not empty order.shippedAt}"><span><fmt:message key="order.shippedAt"/>&#32;<b><c:out value="${order.shippedAtText}"/></b></span></c:if>
                        <c:if test="${not empty order.deliveredAt}"><span><fmt:message key="order.deliveredAt"/>&#32;<b><c:out value="${order.deliveredAtText}"/></b></span></c:if>
                    </div>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/orders"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="showroom.form.back"/></a>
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
                                <th class="right"><fmt:message key="order.unitPrice"/></th>
                                <th class="right"><fmt:message key="receipt.lineTotal"/></th>
                            </tr></thead>
                            <tbody>
                            <c:forEach var="it" items="${order.items}" varStatus="st">
                                <tr>
                                    <td class="muted">${st.count}</td>
                                    <td class="mono"><c:out value="${it.sku}"/></td>
                                    <td><c:out value="${it.productName}"/><c:if test="${not empty it.variantDesc}"><span class="inv-sub"><c:out value="${it.variantDesc}"/></span></c:if></td>
                                    <td class="right num">${it.qty}</td>
                                    <td class="right num"><fmt:formatNumber value="${it.unitPrice}" maxFractionDigits="0"/></td>
                                    <td class="right num"><fmt:formatNumber value="${it.unitPrice * it.qty}" maxFractionDigits="0"/></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-b">
                        <dl class="kv">
                            <dt><fmt:message key="order.subtotal"/></dt><dd class="num"><fmt:formatNumber value="${order.subtotal}" maxFractionDigits="0"/> ₫</dd>
                            <dt><fmt:message key="order.discount"/><c:if test="${not empty order.coupon}">&#32;(<span class="mono"><c:out value="${order.coupon.code}"/></span>)</c:if></dt><dd class="num">− <fmt:formatNumber value="${order.discount}" maxFractionDigits="0"/> ₫</dd>
                            <dt><fmt:message key="order.shippingFee"/><c:if test="${not empty order.shippingZone}">&#32;(<c:out value="${order.shippingZone.name}"/>)</c:if></dt><dd class="num"><fmt:formatNumber value="${order.shippingFee}" maxFractionDigits="0"/> ₫</dd>
                            <dt><b><fmt:message key="order.total"/></b></dt><dd class="num"><b><fmt:formatNumber value="${order.total}" maxFractionDigits="0"/> ₫</b></dd>
                        </dl>
                    </div>
                </div>

                <div>
                    <div class="card">
                        <div class="card-h"><h3><fmt:message key="order.delivery"/></h3></div>
                        <div class="card-b">
                            <dl class="kv">
                                <dt><fmt:message key="order.customer"/></dt>
                                <dd><b><c:out value="${order.user.fullName}"/></b><span class="inv-sub"><c:out value="${order.user.email}"/></span></dd>
                                <dt><fmt:message key="order.receiver"/></dt>
                                <dd><c:out value="${order.receiverName}"/><span class="inv-sub mono"><c:out value="${order.receiverPhone}"/></span></dd>
                                <dt><fmt:message key="order.address"/></dt>
                                <dd><c:out value="${order.shippingAddress}"/><span class="inv-sub"><c:out value="${order.province}"/></span></dd>
                                <dt><fmt:message key="order.payment"/></dt>
                                <dd><fmt:message key="order.method.${order.paymentMethod}"/>
                                    <c:forEach var="p" items="${order.payments}"><span class="inv-sub"><fmt:formatNumber value="${p.amount}" maxFractionDigits="0"/> ₫ · <fmt:message key="payment.status.${p.status}"/></span></c:forEach></dd>
                                <c:if test="${not empty order.trackingCode}"><dt><fmt:message key="order.trackingCode"/></dt><dd class="mono"><c:out value="${order.trackingCode}"/></dd></c:if>
                                <c:if test="${not empty order.note}"><dt><fmt:message key="receipt.note"/></dt><dd class="pre"><c:out value="${order.note}"/></dd></c:if>
                                <c:if test="${not empty order.cancelReason}"><dt><fmt:message key="order.cancelReason"/></dt><dd class="pre"><c:out value="${order.cancelReason}"/></dd></c:if>
                                <c:if test="${not empty order.returnReason}"><dt><fmt:message key="order.returnReason"/></dt><dd class="pre"><c:out value="${order.returnReason}"/></dd></c:if>
                            </dl>
                        </div>
                    </div>

                    <c:if test="${order.status == 'PENDING' or order.status == 'CONFIRMED' or order.status == 'SHIPPING' or order.status == 'RETURN_REQUESTED'}">
                        <div class="card" style="margin-top:16px">
                            <div class="card-h"><h3><fmt:message key="receipt.actions"/></h3></div>
                            <div class="card-b">
                                <div class="inv-actions">
                                    <c:choose>
                                        <c:when test="${order.status == 'PENDING'}">
                                            <form action="${ctx}/admin/orders/confirm" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${order.id}">
                                                <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="order.action.confirm"/></button>
                                            </form>
                                        </c:when>
                                        <c:when test="${order.status == 'CONFIRMED'}">
                                            <form action="${ctx}/admin/orders/ship" method="post" class="inv-actions">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${order.id}">
                                                <label class="sr-only" for="trackingCode"><fmt:message key="order.trackingCode"/></label>
                                                <input type="text" id="trackingCode" name="trackingCode" maxlength="50" class="inp" placeholder="<fmt:message key='order.trackingPlaceholder'/>">
                                                <button type="submit" class="btn pri"><svg class="ic"><use href="#i-truck"/></svg><fmt:message key="order.action.ship"/></button>
                                            </form>
                                        </c:when>
                                        <c:when test="${order.status == 'SHIPPING'}">
                                            <form action="${ctx}/admin/orders/deliver" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${order.id}">
                                                <button type="submit" class="btn pri"
                                                        data-confirm="<fmt:message key='order.confirmDeliver.title'><fmt:param value='${order.code}'/></fmt:message>|<fmt:message key='order.confirmDeliver.msg'/>"
                                                        data-confirm-ok="<fmt:message key='order.action.deliver'/>"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="order.action.deliver"/></button>
                                            </form>
                                        </c:when>
                                        <c:otherwise>
                                            <form action="${ctx}/admin/orders/return" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${order.id}">
                                                <button type="submit" class="btn pri"
                                                        data-confirm="<fmt:message key='order.confirmReturn.title'><fmt:param value='${order.code}'/></fmt:message>|<fmt:message key='order.confirmReturn.msg'/>"
                                                        data-confirm-ok="<fmt:message key='order.action.return'/>"><svg class="ic"><use href="#i-refresh-cw"/></svg><fmt:message key="order.action.return"/></button>
                                            </form>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <c:if test="${order.status == 'PENDING'}">
                                    <form action="${ctx}/admin/orders/cancel" method="post" style="margin-top:14px">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${order.id}">
                                        <div class="fld">
                                            <label for="reason"><fmt:message key="order.cancelReason"/></label>
                                            <textarea id="reason" name="reason" maxlength="500" rows="2" class="inp" required></textarea>
                                        </div>
                                        <button type="submit" class="btn ghost" style="margin-top:8px"><svg class="ic"><use href="#i-x"/></svg><fmt:message key="order.action.cancel"/></button>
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
