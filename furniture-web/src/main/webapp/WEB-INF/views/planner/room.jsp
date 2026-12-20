<%-- Thiết kế phòng 3D (Pham Nhut Gia Huy, 04/12). Không cần đăng nhập, không lưu lên server:
     room-planner.js lưu phòng + đồ đã đặt vào localStorage của trình duyệt.
     Trái: kích thước phòng, tìm sản phẩm (/room-planner/products), đồ trong phòng.
     Giữa: mặt bằng 2D (SVG) để kéo góc tường / đồ; đồ không ra khỏi phòng, không xuyên qua nhau, nâng lên cao bằng ô Cách mặt sàn. Phải: khung 3D dựng bằng CSS 3D, ảnh sản phẩm dán lên khối hộp đúng kích thước.
     Chữ cho JS nằm ở data-* của #rp (giá trị không được chứa dấu "). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/room-planner.css" rel="stylesheet">
    <title><fmt:message key="planner.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap rp" id="rp" data-api="${ctx}/room-planner/products"
      data-add="<fmt:message key='planner.add'/>" data-est="<fmt:message key='planner.estSize'/>"
      data-no-results="<fmt:message key='planner.noResults'/>" data-load-error="<fmt:message key='planner.loadError'/>"
      data-empty-room="<fmt:message key='planner.emptyRoom'/>" data-outside="<fmt:message key='planner.outside'/>"
      data-rotate="<fmt:message key='planner.rotate'/>" data-remove="<fmt:message key='planner.remove'/>"
      data-confirm-clear="<fmt:message key='planner.confirmClear'/>" data-storage-off="<fmt:message key='planner.storageOff'/>"
      data-area="<fmt:message key='planner.area'/>" data-min-corners="<fmt:message key='planner.minCorners'/>"
      data-bad-size="<fmt:message key='planner.badSize'/>" data-wall="<fmt:message key='planner.wall'/>"
      data-raised="<fmt:message key='planner.raised'/>" data-no-fit="<fmt:message key='planner.noFit'/>"
      data-too-tall="<fmt:message key='planner.tooTall'/>" data-overlap="<fmt:message key='planner.overlap'/>"
      data-corners="<fmt:message key='planner.corners'/>" data-pick-corner="<fmt:message key='planner.pickCorner'/>">
    <div class="acc-head acc-head-row">
        <div>
            <h1><fmt:message key="planner.heading"/></h1>
            <p class="grey"><fmt:message key="planner.lead"/></p>
        </div>
        <button type="button" class="btn btn-line" id="rpClear"><fmt:message key="planner.clearAll"/></button>
    </div>
    <p class="rp-warn" id="rpWarn" hidden></p>

    <div class="rp-layout">
        <aside class="rp-side">
            <section class="rp-box">
                <h2><fmt:message key="planner.room"/></h2>
                <form class="rp-size" id="rpRoomForm" novalidate>
                    <label><span><fmt:message key="planner.length"/></span><input class="input" type="number" name="length" min="50" max="5000" step="1" required></label>
                    <label><span><fmt:message key="planner.width"/></span><input class="input" type="number" name="width" min="50" max="5000" step="1" required></label>
                    <label><span><fmt:message key="planner.height"/></span><input class="input" type="number" name="height" min="50" max="1000" step="1" required></label>
                    <button type="button" class="btn btn-line" id="rpRect"><fmt:message key="planner.apply"/></button>
                </form>
                <div class="rp-corners">
                    <b id="rpCorners"></b>
                    <span class="rp-row">
                        <button type="button" class="btn btn-ink rp-sm" id="rpAddCorner"><fmt:message key="planner.addCorner"/></button>
                        <button type="button" class="btn btn-line rp-sm" id="rpDelCorner"><fmt:message key="planner.delCorner"/></button>
                    </span>
                </div>
                <p class="small grey"><fmt:message key="planner.cornerHint"/></p>
                <p class="small grey"><fmt:message key="planner.roomHint"/></p>
                <p class="small" id="rpArea"></p>
            </section>

            <section class="rp-box" id="rpSel" hidden>
                <h2><fmt:message key="planner.selected"/></h2>
                <p class="rp-sel-name" id="rpSelName"></p>
                <label class="rp-range"><span><fmt:message key="planner.rotation"/> <b id="rpRotVal"></b>°</span>
                    <input type="range" id="rpRot" min="0" max="359" step="1"></label>
                <label class="rp-range"><span><fmt:message key="planner.elevation"/></span>
                    <span class="rp-zrow"><input type="range" id="rpZ" min="0" step="1" aria-label="<fmt:message key='planner.elevation'/>">
                    <input class="input" type="number" id="rpZNum" min="0" step="1" aria-label="<fmt:message key='planner.elevation'/>"></span></label>
                <p class="small grey"><fmt:message key="planner.elevationHint"/></p>
                <div class="rp-row">
                    <button type="button" class="btn btn-line rp-sm" id="rpRot90"><fmt:message key="planner.rotate"/></button>
                    <button type="button" class="btn btn-line rp-sm" id="rpDel"><fmt:message key="planner.remove"/></button>
                </div>
            </section>

            <section class="rp-box">
                <h2><fmt:message key="planner.addProducts"/></h2>
                <label class="sr-only" for="rpQ"><fmt:message key="planner.search"/></label>
                <input class="input" type="search" id="rpQ" placeholder="<fmt:message key='planner.searchPlaceholder'/>" autocomplete="off">
                <ul class="rp-results" id="rpResults" aria-live="polite"></ul>
                <button type="button" class="btn btn-line btn-block rp-sm" id="rpMore" hidden><fmt:message key="planner.loadMore"/></button>
            </section>

            <section class="rp-box">
                <h2><fmt:message key="planner.inRoom"/> <span class="grey" id="rpCount"></span></h2>
                <ul class="rp-items" id="rpItems"></ul>
            </section>
        </aside>

        <div class="rp-views">
            <section class="rp-view">
                <header><b><fmt:message key="planner.view2d"/></b><span class="small grey"><fmt:message key="planner.planHint"/></span></header>
                <svg class="rp-plan" id="rpPlan" role="img" aria-label="<fmt:message key='planner.view2d'/>"></svg>
            </section>
            <section class="rp-view">
                <header>
                    <b><fmt:message key="planner.view3d"/></b>
                    <span class="small grey"><fmt:message key="planner.viewHint"/></span>
                    <span class="rp-row">
                        <button type="button" class="btn btn-line rp-sm" id="rpViewReset"><fmt:message key="planner.resetView"/></button>
                        <button type="button" class="btn btn-line rp-sm" id="rpViewTop"><fmt:message key="planner.topView"/></button>
                    </span>
                </header>
                <div class="rp-3d" id="rp3d"><div class="rp-stage" id="rpStage"></div></div>
            </section>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/room-planner.js"></script>
</body>
</html>
