<%-- Chi tiết 1 yêu cầu báo giá B2B (F9 – Nguyễn Ngọc Tường Vy, STAFF + ADMIN).
     NEW: sửa thông tin, soạn dòng, gửi báo giá hoặc từ chối · QUOTED / EXPIRED / REJECTED(đã báo giá): báo giá lại · ACCEPTED: chuyển thành đơn.
     Giảm quá mức cho phép: nút Gửi vẫn hiện nhưng EJB chặn STAFF (JSP chỉ ghi chú). Lỗi dòng thứ i nằm ở ${errors['line' += i]}. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <link href="${ctx}/assets/css/quote.css" rel="stylesheet">
    <title><c:out value="${quote.code}"/> · <fmt:message key="common.businessQuotes"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="quotes.admin.crumb" var="crumb"/>
<c:set var="crumbHref" value="/admin/quotes"/>
<c:set var="crumbSub" value="${quote.code}"/>
<c:set var="st" value="${quote.displayStatus}"/>
<c:set var="isNew" value="${quote.status == 'NEW'}"/>
<c:set var="stClass" value="${st == 'NEW' ? 'warning' : st == 'ACCEPTED' or st == 'CONVERTED' ? 'good' : st == 'REJECTED' ? 'critical' : st == 'EXPIRED' ? '' : 'info'}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1 class="mono"><c:out value="${quote.code}"/></h1>
                    <div class="meta">
                        <span class="st ${stClass}"><fmt:message key="quotes.status.${st}"/></span>
                        <span><fmt:message key="quotes.col.created"/>&#32;<b><c:out value="${quote.createdAtText}"/></b></span>
                        <c:if test="${not empty quote.validUntil}"><span><fmt:message key="quotes.col.validUntil"/>&#32;<b><c:out value="${quote.validUntilText}"/></b></span></c:if>
                        <c:if test="${not empty quote.staff}"><span><fmt:message key="quotes.admin.staff"/>&#32;<b><c:out value="${quote.staff.fullName}"/></b></span></c:if>
                        <c:if test="${not empty quote.appointment}"><span><fmt:message key="quotes.admin.fromAppt"><fmt:param value="${fn:escapeXml(quote.appointment.code)}"/></fmt:message></span></c:if>
                    </div>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/quotes"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="appt.admin.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>
            <c:if test="${empty quote.email}"><div class="alert alert-warning" role="alert"><span><fmt:message key="quotes.admin.needEmail"/></span></div></c:if>

            <div class="grid g-32 appt-detail">
                <div>
                    <div class="card">
                        <div class="card-h"><h3><fmt:message key="quotes.admin.editInfo"/></h3></div>
                        <div class="card-b">
                            <c:choose>
                                <c:when test="${isNew}">
                                    <form action="${ctx}/admin/quotes/update" method="post" novalidate>
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${quote.id}">
                                        <div class="form">
                                            <c:set var="fieldCls" value="fld"/>
                                            <c:set var="inpCls" value="inp"/>
                                            <%@ include file="/WEB-INF/views/quote/_fields.jspf" %>
                                        </div>
                                        <div class="form-actions"><button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="quotes.admin.saveInfo"/></button></div>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <dl class="kv">
                                        <dt><fmt:message key="quotes.field.company"/></dt><dd><c:out value="${quote.companyName}"/></dd>
                                        <dt><fmt:message key="quotes.field.contact"/></dt><dd><c:out value="${quote.contactName}"/> · <span class="mono"><c:out value="${quote.phone}"/></span></dd>
                                        <dt><fmt:message key="quotes.field.email"/></dt><dd><c:out value="${quote.email}"/></dd>
                                        <dt><fmt:message key="quotes.field.spaceGroup"/></dt><dd><fmt:message key="appt.space.${quote.spaceGroup}"/></dd>
                                        <c:if test="${not empty quote.areaM2}"><dt><fmt:message key="quotes.field.area"/></dt><dd><c:out value="${quote.areaM2}"/></dd></c:if>
                                        <c:if test="${not empty quote.budget}"><dt><fmt:message key="quotes.field.budget"/></dt><dd><fmt:formatNumber value="${quote.budget}" maxFractionDigits="0"/> ₫</dd></c:if>
                                        <dt><fmt:message key="quotes.field.requirement"/></dt><dd class="qt-pre"><c:out value="${quote.requirement}"/></dd>
                                        <c:if test="${not empty quote.rejectReason}"><dt><fmt:message key="quotes.view.rejectReason"/></dt><dd class="qt-pre"><c:out value="${quote.rejectReason}"/></dd></c:if>
                                        <c:if test="${quote.status == 'CONVERTED'}">
                                            <dt><fmt:message key="quotes.admin.delivery"/></dt>
                                            <dd><c:out value="${quote.receiverName}"/> · <c:out value="${quote.receiverPhone}"/><br><c:out value="${quote.shippingAddress}"/>, <c:out value="${quote.province}"/></dd>
                                            <dt><fmt:message key="quotes.admin.order"/></dt>
                                            <dd><a class="mono u" href="${ctx}/admin/orders/view?id=${quote.order.id}"><c:out value="${quote.order.code}"/></a></dd>
                                        </c:if>
                                    </dl>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <div class="card" style="margin-top:16px">
                        <div class="card-h"><h3><fmt:message key="quotes.admin.lines"/></h3>
                            <c:if test="${isNew}"><button type="button" class="btn" id="addLine"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="quotes.admin.addLine"/></button></c:if>
                        </div>
                        <c:choose>
                            <c:when test="${isNew}">
                                <form action="${ctx}/admin/quotes/lines" method="post" novalidate>
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="id" value="${quote.id}">
                                    <c:if test="${not empty errors.lines}"><div class="alert alert-danger" style="margin:10px 16px 0"><span><c:out value="${errors.lines}"/></span></div></c:if>
                                    <div class="tbl-wrap" style="margin-top:10px">
                                        <table class="tbl inv-lines" id="qLines" data-deep="${deepPercent}" data-off="<fmt:message key='quotes.sum.discount'/>">
                                            <thead><tr>
                                                <th><fmt:message key="quotes.line.product"/></th>
                                                <th class="right"><fmt:message key="quotes.line.qty"/></th>
                                                <th class="right"><fmt:message key="quotes.line.price"/></th>
                                                <th class="right"><fmt:message key="quotes.line.lineTotal"/></th>
                                                <th class="act"></th>
                                            </tr></thead>
                                            <tbody>
                                            <c:forEach var="ln" items="${lines}" varStatus="s">
                                                <c:set var="lineErr" value="${errors['line' += s.index]}"/>
                                                <tr>
                                                    <td>
                                                        <select name="variantId" class="inp ${not empty lineErr ? 'is-invalid' : ''}" aria-label="<fmt:message key='quotes.line.product'/>">
                                                            <option value=""><fmt:message key="quotes.admin.pickVariant"/></option>
                                                            <c:forEach var="v" items="${variants}"><option value="${v.id}" data-price="${v.price.toPlainString()}" ${ln.variantId == v.id ? 'selected' : ''}><c:out value="${v.sku} — ${v.product.name}${empty v.label ? '' : ' (' += v.label += ')'} — ${v.price.toPlainString()}"/></option></c:forEach>
                                                        </select>
                                                        <c:if test="${not empty lineErr}"><div class="qt-line-err"><c:out value="${lineErr}"/></div></c:if>
                                                    </td>
                                                    <td class="right"><input type="number" name="qty" min="1" max="9999" class="inp qty right" value="<c:out value='${ln.qty}'/>" aria-label="<fmt:message key='quotes.line.qty'/>"></td>
                                                    <td class="right"><input type="text" name="unitPrice" inputmode="numeric" class="inp cost right" value="<c:out value='${ln.unitPrice}'/>" aria-label="<fmt:message key='quotes.line.price'/>"></td>
                                                    <td class="right num line-total">0</td>
                                                    <td class="act"><button type="button" class="btn sm ghost" data-remove aria-label="<fmt:message key='quotes.admin.removeLine'/>"><svg class="ic"><use href="#i-x"/></svg></button></td>
                                                </tr>
                                            </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                    <div class="qt-totals">
                                        <span><fmt:message key="quotes.sum.retail"/>: <b class="num" id="sumRetail">0</b> ₫</span>
                                        <span><fmt:message key="quotes.sum.quoted"/>: <b class="num" id="sumQuote">0</b> ₫</span>
                                        <span id="sumPct"></span>
                                    </div>
                                    <p class="qt-warn" id="deepWarn" hidden style="padding:0 16px"><fmt:message key="quotes.admin.deepHint"><fmt:param value="${deepPercent}"/></fmt:message></p>
                                    <div class="form-actions"><button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="quotes.admin.saveLines"/></button></div>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <div class="tbl-wrap">
                                    <table class="tbl">
                                        <thead><tr>
                                            <th><fmt:message key="quotes.line.product"/></th>
                                            <th class="right"><fmt:message key="quotes.line.qty"/></th>
                                            <th class="right"><fmt:message key="quotes.line.retail"/></th>
                                            <th class="right"><fmt:message key="quotes.line.price"/></th>
                                            <th class="right"><fmt:message key="quotes.line.lineTotal"/></th>
                                        </tr></thead>
                                        <tbody>
                                        <c:forEach var="i" items="${quote.items}">
                                            <tr>
                                                <td><c:out value="${i.variant.product.name}"/><c:if test="${not empty i.variant.label}"> · <c:out value="${i.variant.label}"/></c:if><br><span class="muted mono"><c:out value="${i.variant.sku}"/></span></td>
                                                <td class="right">${i.qty}</td>
                                                <td class="right qt-old"><fmt:formatNumber value="${i.retailPrice}" maxFractionDigits="0"/> ₫</td>
                                                <td class="right"><fmt:formatNumber value="${i.unitPrice}" maxFractionDigits="0"/> ₫</td>
                                                <td class="right"><fmt:formatNumber value="${i.lineTotal}" maxFractionDigits="0"/> ₫</td>
                                            </tr>
                                        </c:forEach>
                                        <c:if test="${empty quote.items}"><tr><td colspan="5"><div class="empty"><b><fmt:message key="error.quote.noLines"/></b></div></td></tr></c:if>
                                        </tbody>
                                    </table>
                                </div>
                                <div class="qt-totals">
                                    <span><fmt:message key="quotes.sum.retail"/>: <b class="num"><fmt:formatNumber value="${quote.retailTotal}" maxFractionDigits="0"/></b> ₫</span>
                                    <span><fmt:message key="quotes.sum.quoted"/>: <b class="num"><fmt:formatNumber value="${quote.itemsTotal}" maxFractionDigits="0"/></b> ₫</span>
                                    <span><fmt:message key="quotes.sum.discount"><fmt:param value="${quote.discountPercent}"/></fmt:message></span>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <div class="card">
                    <div class="card-h"><h3><fmt:message key="appt.admin.actions"/></h3></div>
                    <div class="card-b appt-actions">
                        <c:if test="${isNew}">
                            <form action="${ctx}/admin/quotes/send" method="post" class="fld">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${quote.id}">
                                <label for="validUntil"><fmt:message key="quotes.col.validUntil"/></label>
                                <input type="date" id="validUntil" name="validUntil" class="inp" required min="${minDate}" max="${maxDate}" value="${defaultValidUntil}">
                                <c:if test="${not canDeep}"><p class="muted"><fmt:message key="quotes.admin.deepHint"><fmt:param value="${deepPercent}"/></fmt:message></p></c:if>
                                <button type="submit" class="btn pri" data-confirm="<fmt:message key='quotes.admin.sendConfirm'/>" data-confirm-ok="<fmt:message key='quotes.admin.send'/>"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="quotes.admin.send"/></button>
                            </form>
                            <hr>
                            <details>
                                <summary class="btn danger"><fmt:message key="quotes.admin.decline"/></summary>
                                <form action="${ctx}/admin/quotes/decline" method="post" class="fld" style="margin-top:10px" novalidate>
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="id" value="${quote.id}">
                                    <label for="declineReason"><fmt:message key="quotes.admin.declineReason"/></label>
                                    <textarea id="declineReason" name="reason" class="inp" maxlength="500"></textarea>
                                    <button type="submit" class="btn danger"><svg class="ic"><use href="#i-x"/></svg><fmt:message key="quotes.admin.decline"/></button>
                                </form>
                            </details>
                        </c:if>

                        <c:if test="${quote.status == 'QUOTED' or quote.status == 'EXPIRED' or (quote.status == 'REJECTED' and not empty quote.staff)}">
                            <form action="${ctx}/admin/quotes/reopen" method="post">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${quote.id}">
                                <button type="submit" class="btn pri" data-confirm="<fmt:message key='quotes.admin.reopenConfirm'/>" data-confirm-ok="<fmt:message key='quotes.admin.reopen'/>"><svg class="ic"><use href="#i-calendar"/></svg><fmt:message key="quotes.admin.reopen"/></button>
                            </form>
                        </c:if>

                        <c:if test="${quote.status == 'ACCEPTED'}">
                            <form action="${ctx}/admin/quotes/convert" method="post" class="fld" novalidate>
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${quote.id}">
                                <p class="muted"><fmt:message key="quotes.admin.convertHint"/></p>
                                <label for="receiverName"><fmt:message key="quotes.admin.receiver"/></label>
                                <input type="text" id="receiverName" name="receiverName" maxlength="100" class="inp ${not empty errors.receiverName ? 'is-invalid' : ''}" value="<c:out value='${delivery.receiverName}'/>">
                                <span class="invalid-feedback"><c:out value="${errors.receiverName}"/></span>
                                <label for="receiverPhone"><fmt:message key="quotes.admin.receiverPhone"/></label>
                                <input type="tel" id="receiverPhone" name="receiverPhone" maxlength="20" class="inp ${not empty errors.receiverPhone ? 'is-invalid' : ''}" value="<c:out value='${delivery.receiverPhone}'/>">
                                <span class="invalid-feedback"><c:out value="${errors.receiverPhone}"/></span>
                                <label for="province"><fmt:message key="quotes.admin.province"/></label>
                                <select id="province" name="province" class="inp ${not empty errors.province ? 'is-invalid' : ''}">
                                    <option value=""><fmt:message key="account.address.pickProvince"/></option>
                                    <c:forEach var="p" items="${provinces}"><option value="<c:out value='${p}'/>" ${p == delivery.province ? 'selected' : ''}><c:out value="${p}"/></option></c:forEach>
                                </select>
                                <span class="invalid-feedback"><c:out value="${errors.province}"/></span>
                                <label for="shippingAddress"><fmt:message key="quotes.admin.address"/></label>
                                <textarea id="shippingAddress" name="shippingAddress" rows="2" maxlength="400" class="inp ${not empty errors.shippingAddress ? 'is-invalid' : ''}"><c:out value="${delivery.shippingAddress}"/></textarea>
                                <span class="invalid-feedback"><c:out value="${errors.shippingAddress}"/></span>
                                <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="quotes.admin.convert"/></button>
                            </form>
                        </c:if>

                        <c:if test="${quote.status == 'CONVERTED'}"><p class="muted"><fmt:message key="quotes.view.order"><fmt:param value="${quote.order.code}"/></fmt:message></p></c:if>
                        <c:if test="${quote.status == 'REJECTED' and empty quote.staff}"><p class="muted"><fmt:message key="quotes.admin.declinedHint"/></p></c:if>
                    </div>
                </div>
            </div>

            <c:if test="${isNew}">
                <%-- Mẫu 1 dòng trống, quote-form.js chép ra khi bấm Thêm dòng --%>
                <template id="lineTpl">
                    <tr>
                        <td>
                            <select name="variantId" class="inp" aria-label="<fmt:message key='quotes.line.product'/>">
                                <option value=""><fmt:message key="quotes.admin.pickVariant"/></option>
                                <c:forEach var="v" items="${variants}"><option value="${v.id}" data-price="${v.price.toPlainString()}"><c:out value="${v.sku} — ${v.product.name}${empty v.label ? '' : ' (' += v.label += ')'} — ${v.price.toPlainString()}"/></option></c:forEach>
                            </select>
                        </td>
                        <td class="right"><input type="number" name="qty" min="1" max="9999" value="1" class="inp qty right" aria-label="<fmt:message key='quotes.line.qty'/>"></td>
                        <td class="right"><input type="text" name="unitPrice" inputmode="numeric" class="inp cost right" aria-label="<fmt:message key='quotes.line.price'/>"></td>
                        <td class="right num line-total">0</td>
                        <td class="act"><button type="button" class="btn sm ghost" data-remove aria-label="<fmt:message key='quotes.admin.removeLine'/>"><svg class="ic"><use href="#i-x"/></svg></button></td>
                    </tr>
                </template>
            </c:if>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
<c:if test="${isNew}"><script src="${ctx}/assets/js/quote-form.js"></script></c:if>
</body>
</html>
