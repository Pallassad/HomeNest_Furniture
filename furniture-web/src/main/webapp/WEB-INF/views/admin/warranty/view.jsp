<%-- Chi tiết 1 yêu cầu bảo hành + nút xử lý theo trạng thái (F12 – Nguyễn Ngọc Tường Vy, STAFF + ADMIN).
     NEW / ASSIGNED: phân công hoặc đổi lịch · ASSIGNED: bắt đầu · IN_PROGRESS: hoàn tất · còn mở: từ chối. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><c:out value="${claim.code}"/> · <fmt:message key="nav.warranty"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="warranty.admin.crumb" var="crumb"/>
<c:set var="crumbHref" value="/admin/warranty"/>
<c:set var="crumbSub" value="${claim.code}"/>
<c:set var="st" value="${claim.status}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1 class="mono"><c:out value="${claim.code}"/></h1>
                    <div class="meta">
                        <span class="st ${st == 'NEW' ? 'warning' : st == 'DONE' ? 'good' : st == 'REJECTED' ? 'critical' : st == 'CANCELLED' ? '' : 'info'}"><fmt:message key="warranty.status.${st}"/></span>
                        <span class="tag ${claim.paid ? 'blue' : ''}"><fmt:message key="${claim.paid ? 'warranty.paid' : 'warranty.free'}"/></span>
                        <span><fmt:message key="warranty.createdAt"/>&#32;<b><c:out value="${claim.createdAtText}"/></b></span>
                    </div>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/warranty"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="appt.admin.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="grid g-32 appt-detail">
                <div class="card">
                    <div class="card-h"><h3><fmt:message key="warranty.admin.details"/></h3></div>
                    <div class="card-b">
                        <dl class="kv">
                            <dt><fmt:message key="warranty.type"/></dt><dd><fmt:message key="warranty.type.${claim.type}"/></dd>
                            <dt><fmt:message key="warranty.product"/></dt><dd><c:out value="${claim.orderItem.productName}"/><c:if test="${not empty claim.orderItem.variantDesc}"> · <c:out value="${claim.orderItem.variantDesc}"/></c:if></dd>
                            <dt><fmt:message key="warranty.order"/></dt><dd><a class="mono u" href="${ctx}/admin/orders/view?id=${claim.orderItem.order.id}"><c:out value="${claim.orderItem.order.code}"/></a></dd>
                            <dt><fmt:message key="warranty.admin.until"/></dt><dd><c:choose><c:when test="${claim.orderItem.warrantyMonths == 0}"><fmt:message key="warranty.form.none"/></c:when><c:otherwise><c:out value="${claim.orderItem.warrantyUntilText}"/></c:otherwise></c:choose></dd>
                            <dt><fmt:message key="warranty.customer"/></dt><dd><c:out value="${claim.user.fullName}"/>&#32;<span class="muted">@<c:out value="${claim.user.username}"/></span></dd>
                            <dt><fmt:message key="warranty.address"/></dt><dd class="pre"><c:out value="${claim.serviceAddress}"/></dd>
                            <c:if test="${not empty claim.preferredDate}"><dt><fmt:message key="warranty.preferredDate"/></dt><dd><c:out value="${claim.preferredDateText}"/></dd></c:if>
                            <dt><fmt:message key="warranty.description"/></dt><dd class="pre"><c:out value="${claim.description}"/></dd>
                            <c:if test="${not empty claim.imageList}">
                                <dt><fmt:message key="warranty.images"/></dt>
                                <dd><div class="wc-photos">
                                    <c:forEach var="url" items="${claim.imageList}"><a href="${ctx}${url}" target="_blank" rel="noopener noreferrer"><img src="${ctx}${url}" alt="" style="width:80px;height:80px;object-fit:cover;border-radius:6px;margin:0 8px 8px 0"></a></c:forEach>
                                </div></dd>
                            </c:if>
                            <dt><fmt:message key="warranty.technician"/></dt><dd><c:choose><c:when test="${empty claim.technician}"><span class="muted">—</span></c:when><c:otherwise><c:out value="${claim.technician.fullName}"/></c:otherwise></c:choose></dd>
                            <dt><fmt:message key="warranty.scheduledAt"/></dt><dd class="mono"><c:choose><c:when test="${empty claim.scheduledAt}"><span class="muted">—</span></c:when><c:otherwise><b><c:out value="${claim.scheduledAtText}"/></b></c:otherwise></c:choose></dd>
                            <c:if test="${claim.paid}"><dt><fmt:message key="warranty.fee"/></dt><dd><fmt:formatNumber value="${claim.fee}" maxFractionDigits="0"/> ₫</dd></c:if>
                            <c:if test="${not empty claim.resultNote}"><dt><fmt:message key="${st == 'REJECTED' ? 'warranty.admin.rejectReason' : 'warranty.resultNote'}"/></dt><dd class="pre"><c:out value="${claim.resultNote}"/></dd></c:if>
                            <c:if test="${not empty claim.completedAt}"><dt><fmt:message key="warranty.completedAt"/></dt><dd class="mono"><c:out value="${claim.completedAtText}"/></dd></c:if>
                        </dl>
                    </div>
                </div>

                <div class="card">
                    <div class="card-h"><h3><fmt:message key="appt.admin.actions"/></h3></div>
                    <div class="card-b appt-actions">
                        <c:if test="${st == 'NEW' or st == 'ASSIGNED'}">
                            <form action="${ctx}/admin/warranty/assign" method="post" class="fld">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${claim.id}">
                                <label for="techId"><fmt:message key="warranty.technician"/></label>
                                <select id="techId" name="technicianId" class="inp" required>
                                    <option value=""><fmt:message key="appt.admin.pickStaff"/></option>
                                    <c:forEach var="u" items="${staffList}">
                                        <option value="${u.id}" ${(not empty claim.technician ? claim.technician.id == u.id : u.id == sessionScope.currentUser.id) ? 'selected' : ''}><c:out value="${u.fullName}"/> (<fmt:message key="role.${u.role}.short"/>)</option>
                                    </c:forEach>
                                </select>
                                <label><fmt:message key="warranty.scheduledAt"/></label>
                                <div class="appt-resched">
                                    <input type="date" name="date" class="inp" required min="${todayIso}" max="${maxDateIso}" value="${claim.scheduledDateIso}" aria-label="<fmt:message key='appt.newDate'/>">
                                    <input type="time" name="time" class="inp" required step="900" value="${claim.scheduledTimeIso}" aria-label="<fmt:message key='appt.newTime'/>">
                                </div>
                                <c:if test="${claim.paid}">
                                    <label for="feeEst"><fmt:message key="warranty.admin.feeEstimate"/></label>
                                    <input type="text" id="feeEst" name="fee" class="inp" inputmode="numeric" maxlength="16" value="${claim.fee.signum() > 0 ? claim.fee.toPlainString() : ''}">
                                </c:if>
                                <button type="submit" class="btn pri"><svg class="ic"><use href="#i-calendar"/></svg><fmt:message key="${st == 'NEW' ? 'warranty.action.assign' : 'warranty.action.reschedule'}"/></button>
                            </form>
                        </c:if>

                        <c:if test="${st == 'ASSIGNED'}">
                            <hr>
                            <form action="${ctx}/admin/warranty/start" method="post">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${claim.id}">
                                <c:choose>
                                    <c:when test="${claim.started}">
                                        <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="warranty.action.start"/></button>
                                    </c:when>
                                    <c:otherwise>
                                        <button type="button" class="btn pri" disabled aria-describedby="startHint"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="warranty.action.start"/></button>
                                        <p class="muted" id="startHint" style="margin-top:8px"><fmt:message key="warranty.admin.notStartedHint"/></p>
                                    </c:otherwise>
                                </c:choose>
                            </form>
                        </c:if>

                        <c:if test="${st == 'IN_PROGRESS'}">
                            <form action="${ctx}/admin/warranty/complete" method="post" class="fld">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${claim.id}">
                                <c:if test="${not claim.started}">
                                    <p class="muted" id="doneHint"><fmt:message key="warranty.admin.notStartedHint"/></p>
                                </c:if>
                                <label for="doneNote"><fmt:message key="warranty.resultNote"/></label>
                                <textarea id="doneNote" name="resultNote" class="inp" maxlength="1000"></textarea>
                                <c:if test="${claim.paid}">
                                    <label for="feeFinal"><fmt:message key="warranty.admin.feeFinal"/></label>
                                    <input type="text" id="feeFinal" name="fee" class="inp" inputmode="numeric" maxlength="16" value="${claim.fee.signum() > 0 ? claim.fee.toPlainString() : ''}">
                                </c:if>
                                <button type="submit" class="btn pri" ${claim.started ? '' : 'disabled aria-describedby="doneHint"'}><svg class="ic"><use href="#i-check"/></svg><fmt:message key="warranty.action.complete"/></button>
                            </form>
                        </c:if>

                        <c:if test="${claim.open}">
                            <hr>
                            <details>
                                <summary class="btn danger"><fmt:message key="warranty.action.reject"/></summary>
                                <form action="${ctx}/admin/warranty/reject" method="post" class="fld" style="margin-top:10px">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="id" value="${claim.id}">
                                    <label for="rejNote"><fmt:message key="warranty.admin.rejectReason"/></label>
                                    <textarea id="rejNote" name="resultNote" class="inp" maxlength="1000" required></textarea>
                                    <button type="submit" class="btn danger"
                                            data-confirm="<fmt:message key='warranty.admin.confirmReject'><fmt:param value='${fn:escapeXml(claim.code)}'/></fmt:message>"
                                            data-confirm-ok="<fmt:message key='warranty.action.reject'/>"><svg class="ic"><use href="#i-x"/></svg><fmt:message key="warranty.action.reject"/></button>
                                </form>
                            </details>
                        </c:if>

                        <c:if test="${st == 'CANCELLED'}"><p class="muted"><fmt:message key="warranty.admin.cancelledByCustomer"/></p></c:if>
                        <c:if test="${st == 'DONE' or st == 'REJECTED'}"><p class="muted"><fmt:message key="warranty.admin.noActions"/></p></c:if>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
