<%-- Chi tiết yêu cầu thu cũ + nút xử lý theo trạng thái (F13 – Phạm Nhựt Gia Huy, STAFF + ADMIN). Chốt giá không có ô nhập giá: giá lấy từ khung giá. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/tradein.css?v=1" rel="stylesheet">
    <title><c:out value="${tr.code}"/> · <fmt:message key="nav.tradeIns"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="tradein.admin.title" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <c:set var="s" value="${tr.status}"/>
            <div class="ph">
                <div>
                    <h1 class="mono"><c:out value="${tr.code}"/></h1>
                    <div class="meta">
                        <span class="st ${s == 'NEW' ? 'warning' : s == 'COMPLETED' ? 'good' : s == 'REJECTED' or s == 'DECLINED' ? 'critical' : s == 'CANCELLED' ? '' : 'info'}"><fmt:message key="tradein.status.${s}"/></span>
                        <span><fmt:message key="tradein.col.created"/>&#32;<b><c:out value="${tr.createdAtText}"/></b></span>
                    </div>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/trade-ins"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="appt.admin.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="grid g-32 appt-detail">
                <div class="card">
                    <div class="card-h"><h3><fmt:message key="warranty.admin.details"/></h3></div>
                    <div class="card-b">
                        <dl class="kv">
                            <dt><fmt:message key="tradein.col.customer"/></dt><dd><c:out value="${tr.user.fullName}"/>&#32;<span class="muted">@<c:out value="${tr.user.username}"/></span><br><span class="muted"><c:out value="${tr.user.email}"/></span></dd>
                            <dt><fmt:message key="tradein.field.phone"/></dt><dd><c:out value="${tr.phone}"/></dd>
                            <dt><fmt:message key="tradein.field.method"/></dt><dd><fmt:message key="tradein.method.${tr.method}"/>:
                                <c:choose><c:when test="${tr.method == 'SHOWROOM'}"><c:out value="${tr.showroom.name}"/></c:when><c:otherwise><span class="pre"><c:out value="${tr.pickupAddress}"/></span></c:otherwise></c:choose></dd>
                            <dt><fmt:message key="tradein.field.description"/></dt><dd class="pre"><c:out value="${tr.description}"/></dd>
                            <dt><fmt:message key="tradein.field.images"/></dt>
                            <dd><div class="wc-photos">
                                <c:forEach var="url" items="${tr.imageList}"><a href="${ctx}${url}" target="_blank" rel="noopener noreferrer"><img src="${ctx}${url}" alt="" style="width:80px;height:80px;object-fit:cover;border-radius:6px;margin:0 8px 8px 0"></a></c:forEach>
                            </div></dd>
                            <dt><fmt:message key="tradein.admin.guess"/></dt>
                            <dd><c:choose>
                                <c:when test="${tr.classified}"><b><c:out value="${tr.type.name}"/></b> · ${tr.grade} · <fmt:formatNumber value="${tr.estPrice}" maxFractionDigits="0"/> ₫
                                    <span class="muted"><fmt:message key="${tr.classifiedBy == 'AI' ? 'tradein.view.byAi' : 'tradein.view.byCustomer'}"/></span>
                                    <c:if test="${not empty tr.aiNote}"><br><span class="pre"><c:out value="${tr.aiNote}"/></span></c:if></c:when>
                                <c:otherwise><span class="muted"><fmt:message key="tradein.admin.unclassified"/></span></c:otherwise>
                            </c:choose></dd>
                            <c:if test="${not empty tr.scheduledAt}"><dt><fmt:message key="tradein.admin.schedule"/></dt><dd class="mono"><c:out value="${tr.scheduledAtText}"/><c:if test="${not empty tr.staff}"> · <c:out value="${tr.staff.fullName}"/></c:if></dd></c:if>
                            <c:if test="${not empty tr.finalType}">
                                <dt><fmt:message key="tradein.view.final"/></dt>
                                <dd><b><c:out value="${tr.finalType.name}"/></b> · ${tr.finalGrade} · <b class="ti-price"><fmt:formatNumber value="${tr.finalPrice}" maxFractionDigits="0"/> ₫</b>
                                    <c:if test="${not empty tr.inspectNote}"><br><span class="pre"><c:out value="${tr.inspectNote}"/></span></c:if></dd>
                            </c:if>
                            <c:if test="${not empty tr.coupon}"><dt><fmt:message key="tradein.view.coupon"/></dt><dd><a class="mono u" href="${ctx}/admin/coupons?q=${fn:escapeXml(tr.coupon.code)}"><c:out value="${tr.coupon.code}"/></a></dd></c:if>
                            <c:if test="${not empty tr.reason}"><dt><fmt:message key="tradein.field.reason"/></dt><dd class="pre"><c:out value="${tr.reason}"/></dd></c:if>
                            <c:if test="${not empty item}"><dt><fmt:message key="nav.usedStock"/></dt><dd><fmt:message key="tradein.stock.status.${item.status}"/></dd></c:if>
                        </dl>
                    </div>
                </div>

                <div class="card">
                    <div class="card-h"><h3><fmt:message key="appt.admin.actions"/></h3></div>
                    <div class="card-b appt-actions">
                        <c:if test="${s == 'NEW' or s == 'SCHEDULED'}">
                            <form action="${ctx}/admin/trade-ins/schedule" method="post" class="fld">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${tr.id}">
                                <label for="tiStaff"><fmt:message key="tradein.admin.staff"/></label>
                                <select id="tiStaff" name="staffId" class="inp" required>
                                    <option value=""><fmt:message key="appt.admin.pickStaff"/></option>
                                    <c:forEach var="u" items="${staffList}">
                                        <option value="${u.id}" ${(not empty tr.staff ? tr.staff.id == u.id : u.id == sessionScope.currentUser.id) ? 'selected' : ''}><c:out value="${u.fullName}"/> (<fmt:message key="role.${u.role}.short"/>)</option>
                                    </c:forEach>
                                </select>
                                <div class="appt-resched">
                                    <input type="date" name="scheduledDate" class="inp" required min="${todayIso}" value="${tr.scheduledDateIso}" aria-label="<fmt:message key='tradein.admin.date'/>">
                                    <input type="time" name="scheduledTime" class="inp" required step="900" value="${tr.scheduledTimeIso}" aria-label="<fmt:message key='tradein.admin.time'/>">
                                </div>
                                <button type="submit" class="btn pri"><svg class="ic"><use href="#i-calendar"/></svg><fmt:message key="tradein.admin.schedule"/></button>
                            </form>
                            <hr>
                            <form action="${ctx}/admin/trade-ins/receive" method="post">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${tr.id}">
                                <button type="submit" class="btn"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="tradein.admin.receive"/></button>
                            </form>
                        </c:if>

                        <c:if test="${s == 'NEW' or s == 'SCHEDULED' or s == 'RECEIVED' or s == 'OFFERED'}">
                            <hr>
                            <form action="${ctx}/admin/trade-ins/offer" method="post" class="fld" data-ti-offer>
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${tr.id}">
                                <c:set var="pickType" value="${not empty tr.finalType ? tr.finalType.id : (not empty tr.type ? tr.type.id : 0)}"/>
                                <c:set var="pickGrade" value="${not empty tr.finalGrade ? tr.finalGrade : tr.grade}"/>
                                <label for="tiOfferType"><fmt:message key="tradein.field.type"/></label>
                                <select id="tiOfferType" name="typeId" class="inp" required data-ti-type>
                                    <option value=""></option>
                                    <c:forEach var="t" items="${types}"><option value="${t.id}" data-price-a="${t.priceA}" data-price-b="${t.priceB}" data-price-c="${t.priceC}" data-price-d="${t.priceD}" ${pickType == t.id ? 'selected' : ''}><c:out value="${t.name}"/></option></c:forEach>
                                </select>
                                <label for="tiOfferGrade"><fmt:message key="tradein.field.grade"/></label>
                                <select id="tiOfferGrade" name="grade" class="inp" required data-ti-grade>
                                    <option value=""></option>
                                    <c:forEach var="g" items="${['A','B','C','D']}"><option value="${g}" ${pickGrade == g ? 'selected' : ''}><fmt:message key="tradein.grade.${g}"/></option></c:forEach>
                                </select>
                                <p class="muted"><fmt:message key="tradein.admin.offerHint"/> <b class="ti-price" data-ti-price>—</b></p>
                                <label for="tiNote"><fmt:message key="tradein.field.note"/></label>
                                <textarea id="tiNote" name="note" class="inp" maxlength="500"><c:out value="${tr.inspectNote}"/></textarea>
                                <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="tradein.admin.offer"/></button>
                            </form>
                        </c:if>

                        <c:if test="${s == 'NEW' or s == 'SCHEDULED'}">
                            <hr>
                            <details>
                                <summary class="btn danger"><fmt:message key="tradein.admin.reject"/></summary>
                                <form action="${ctx}/admin/trade-ins/reject" method="post" class="fld" style="margin-top:10px">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="id" value="${tr.id}">
                                    <label for="tiReason"><fmt:message key="tradein.field.reason"/></label>
                                    <textarea id="tiReason" name="reason" class="inp" maxlength="500"></textarea>
                                    <button type="submit" class="btn danger"
                                            data-confirm="<fmt:message key='tradein.admin.confirmReject'><fmt:param value='${fn:escapeXml(tr.code)}'/></fmt:message>"
                                            data-confirm-ok="<fmt:message key='tradein.admin.reject'/>"><svg class="ic"><use href="#i-x"/></svg><fmt:message key="tradein.admin.reject"/></button>
                                </form>
                            </details>
                        </c:if>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
<script src="${ctx}/assets/js/tradein.js?v=1"></script>
</body>
</html>
