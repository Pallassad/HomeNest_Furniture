<%-- Chi tiết 1 lịch hẹn + các nút xử lý theo trạng thái (F11, UC21, STAFF + ADMIN).
     PENDING: xác nhận (chọn nhân viên) hoặc hủy. CONFIRMED: hoàn tất hoặc hủy.
     COMPLETED + khảo sát tại nhà: tạo yêu cầu báo giá (QuoteService của Nhóm 4).
     13/12 (@vy): đã có báo giá thì hiện link sang báo giá thay cho nút tạo (F9). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><c:out value="${appt.code}"/> · <fmt:message key="appt.admin.crumb"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="appt.admin.crumb" var="crumb"/>
<c:set var="crumbHref" value="/admin/appointments"/>
<c:set var="crumbSub" value="${appt.code}"/>
<c:set var="stCls" value="${appt.status == 'PENDING' ? 'warning' : appt.status == 'CONFIRMED' ? 'info' : appt.status == 'COMPLETED' ? 'good' : 'critical'}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1 class="mono"><c:out value="${appt.code}"/></h1>
                    <div class="meta">
                        <span class="st ${stCls}"><fmt:message key="appt.status.${appt.status}"/></span>
                        <span><fmt:message key="appt.admin.createdAt"/>&#32;<b><c:out value="${appt.createdAtText}"/></b></span>
                    </div>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/appointments"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="appt.admin.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="grid g-32 appt-detail">
                <div class="card">
                    <div class="card-h"><h3><fmt:message key="appt.admin.details"/></h3></div>
                    <div class="card-b">
                        <dl class="kv">
                            <dt><fmt:message key="appt.when"/></dt><dd class="mono"><b><c:out value="${appt.scheduledAtText}"/></b></dd>
                            <dt><fmt:message key="appt.type"/></dt><dd><fmt:message key="appt.type.${appt.type}"/></dd>
                            <dt><fmt:message key="appt.place"/></dt>
                            <dd>
                                <c:choose>
                                    <c:when test="${appt.homeVisit}">
                                        <c:out value="${appt.visitAddress}"/>
                                        <c:url var="gmaps" value="https://www.google.com/maps/search/"><c:param name="api" value="1"/><c:param name="query" value="${appt.visitAddress}"/></c:url>
                                        <br><a class="u" href="${gmaps}" target="_blank" rel="noopener noreferrer" style="color:var(--accent-ink)"><fmt:message key="showroom.openMap"/></a>
                                    </c:when>
                                    <c:otherwise>
                                        <b><c:out value="${appt.showroom.name}"/></b><br>
                                        <span class="muted"><c:out value="${appt.showroom.address}"/>, <c:out value="${appt.showroom.province}"/>&#32;·&#32;<c:out value="${appt.showroom.hoursText}"/></span>
                                    </c:otherwise>
                                </c:choose>
                            </dd>
                            <dt><fmt:message key="appt.contact"/></dt>
                            <dd><c:out value="${appt.contactName}"/><br><a class="mono u" href="tel:${appt.phone}"><c:out value="${appt.phone}"/></a></dd>
                            <dt><fmt:message key="appt.admin.account"/></dt>
                            <dd>
                                <c:choose>
                                    <c:when test="${empty appt.user}"><span class="muted"><fmt:message key="appt.admin.guest"/></span></c:when>
                                    <c:otherwise><c:out value="${appt.user.fullName}"/>&#32;<span class="muted">@<c:out value="${appt.user.username}"/></span></c:otherwise>
                                </c:choose>
                            </dd>
                            <dt><fmt:message key="appt.spaceGroup"/></dt>
                            <dd><c:choose><c:when test="${empty appt.spaceGroup}"><span class="muted">—</span></c:when><c:otherwise><fmt:message key="appt.space.${appt.spaceGroup}"/></c:otherwise></c:choose></dd>
                            <dt><fmt:message key="appt.note"/></dt>
                            <dd class="pre"><c:choose><c:when test="${empty appt.note}"><span class="muted">—</span></c:when><c:otherwise><c:out value="${appt.note}"/></c:otherwise></c:choose></dd>
                            <dt><fmt:message key="appt.staff"/></dt>
                            <dd><c:choose><c:when test="${empty appt.staff}"><span class="muted"><fmt:message key="appt.admin.noStaff"/></span></c:when><c:otherwise><c:out value="${appt.staff.fullName}"/></c:otherwise></c:choose></dd>
                            <c:if test="${appt.status == 'CANCELLED'}">
                                <dt><fmt:message key="appt.cancelReason"/></dt><dd class="pre"><c:out value="${appt.cancelReason}"/></dd>
                            </c:if>
                        </dl>
                    </div>
                </div>

                <div class="card">
                    <div class="card-h"><h3><fmt:message key="appt.admin.actions"/></h3></div>
                    <div class="card-b appt-actions">
                        <c:if test="${appt.status == 'PENDING'}">
                            <form action="${ctx}/admin/appointments/confirm" method="post" class="fld">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${appt.id}">
                                <label for="staffId"><fmt:message key="appt.admin.assignStaff"/></label>
                                <select id="staffId" name="staffId" class="inp" required>
                                    <option value=""><fmt:message key="appt.admin.pickStaff"/></option>
                                    <c:forEach var="u" items="${staffList}">
                                        <option value="${u.id}" ${u.id == sessionScope.currentUser.id ? 'selected' : ''}><c:out value="${u.fullName}"/> (<fmt:message key="role.${u.role}.short"/>)</option>
                                    </c:forEach>
                                </select>
                                <span class="hint"><fmt:message key="appt.admin.staffRule"/></span>
                                <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="appt.admin.confirm"/></button>
                            </form>
                        </c:if>

                        <c:if test="${appt.status == 'CONFIRMED'}">
                            <form action="${ctx}/admin/appointments/complete" method="post">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${appt.id}">
                                <c:choose>
                                    <c:when test="${appt.started}">
                                        <button type="submit" class="btn pri"
                                                data-confirm="<fmt:message key='appt.admin.confirmComplete.title'><fmt:param value='${fn:escapeXml(appt.code)}'/></fmt:message>|<fmt:message key='appt.admin.confirmComplete.msg'/>"
                                                data-confirm-ok="<fmt:message key='appt.admin.complete'/>"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="appt.admin.complete"/></button>
                                    </c:when>
                                    <c:otherwise>
                                        <button type="button" class="btn pri" disabled aria-describedby="completeHint"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="appt.admin.complete"/></button>
                                        <p class="muted" id="completeHint" style="margin-top:8px"><fmt:message key="appt.admin.completeNotYet"><fmt:param value="${appt.scheduledAtText}"/></fmt:message></p>
                                    </c:otherwise>
                                </c:choose>
                            </form>
                        </c:if>

                        <c:if test="${appt.cancellable}">
                            <hr>
                            <form action="${ctx}/admin/appointments/reschedule" method="post" class="fld">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${appt.id}">
                                <label><fmt:message key="appt.admin.reschedule"/></label>
                                <div class="appt-resched">
                                    <input type="date" name="date" class="inp" required min="${todayIso}" max="${maxDateIso}" value="${appt.scheduledDateIso}" aria-label="<fmt:message key='appt.newDate'/>">
                                    <input type="time" name="time" class="inp" required step="900" value="${appt.scheduledTimeIso}" aria-label="<fmt:message key='appt.newTime'/>">
                                </div>
                                <span class="hint"><fmt:message key="${appt.status == 'CONFIRMED' ? 'appt.admin.rescheduleHintConfirmed' : 'appt.admin.rescheduleHint'}"/></span>
                                <button type="submit" class="btn"
                                        data-confirm="<fmt:message key='appt.admin.confirmReschedule.title'><fmt:param value='${fn:escapeXml(appt.code)}'/></fmt:message>|<fmt:message key='appt.admin.confirmReschedule.msg'/>"
                                        data-confirm-ok="<fmt:message key='appt.rescheduleSubmit'/>"><svg class="ic"><use href="#i-calendar"/></svg><fmt:message key="appt.rescheduleSubmit"/></button>
                            </form>
                            <hr>
                            <form action="${ctx}/admin/appointments/cancel" method="post" class="fld">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${appt.id}">
                                <label for="reason"><fmt:message key="appt.cancelReasonLabel"/></label>
                                <textarea id="reason" name="reason" class="inp" maxlength="500" required placeholder="<fmt:message key='appt.admin.reasonPlaceholder'/>"></textarea>
                                <button type="submit" class="btn danger"
                                        data-confirm="<fmt:message key='appt.admin.confirmCancel.title'><fmt:param value='${fn:escapeXml(appt.code)}'/></fmt:message>|<fmt:message key='appt.admin.confirmCancel.msg'/>"
                                        data-confirm-ok="<fmt:message key='appt.cancelSubmit'/>"><svg class="ic"><use href="#i-x"/></svg><fmt:message key="appt.cancelSubmit"/></button>
                            </form>
                        </c:if>

                        <c:if test="${appt.status == 'COMPLETED' and appt.homeVisit and not empty quote}">
                            <a class="btn pri" href="${ctx}/admin/quotes/view?id=${quote.id}"><svg class="ic"><use href="#i-briefcase-business"/></svg><fmt:message key="quotes.fromAppt.view"><fmt:param value="${fn:escapeXml(quote.code)}"/></fmt:message></a>
                        </c:if>
                        <c:if test="${appt.status == 'COMPLETED' and appt.homeVisit and empty quote}">
                            <form action="${ctx}/admin/appointments/quote" method="post">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${appt.id}">
                                <p class="muted"><fmt:message key="appt.admin.quoteNote"/></p>
                                <button type="submit" class="btn pri"><svg class="ic"><use href="#i-briefcase-business"/></svg><fmt:message key="appt.admin.createQuote"/></button>
                            </form>
                        </c:if>

                        <c:if test="${appt.status == 'CANCELLED' or (appt.status == 'COMPLETED' and not appt.homeVisit)}">
                            <p class="muted"><fmt:message key="appt.admin.noActions"/></p>
                        </c:if>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
