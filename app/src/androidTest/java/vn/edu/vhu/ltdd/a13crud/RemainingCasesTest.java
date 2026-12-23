package vn.edu.vhu.ltdd.a13crud;

import android.widget.TextView;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import org.junit.Test;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.junit.Assert.*;

/** Các ca xóa hết chỉ chạy trên applicationId thử riêng, không chạy trên DB A12/A13 chính. */
public class RemainingCasesTest {
    @org.junit.Before public void requireIsolatedPackage() {
        android.content.Context context=ApplicationProvider.getApplicationContext();
        org.junit.Assume.assumeTrue("Bộ ca có thay đổi dữ liệu chỉ chạy trên package thử riêng", context.getPackageName().endsWith(".remaining"));
    }
    private static final String PREFIX = "CK23";
    private SinhVienDao dao() { return new SinhVienDao(ApplicationProvider.getApplicationContext()); }
    private void clean(SinhVienDao dao) {
        for (SinhVien sv : dao.danhSach(PREFIX, SinhVienDao.SX_MA_SV)) dao.xoa(sv.getId());
    }
    @Test public void validatorsAndVietnameseCsvEscaping() throws Exception {
        SinhVienDao dao = dao(); clean(dao);
        try {
            try (ActivityScenario<FormActivity> s = ActivityScenario.launch(FormActivity.class)) {
                onView(withId(R.id.btnLuu)).perform(click());
                onView(withId(R.id.edtMaSv)).check(matches(hasErrorText("Chưa nhập mã sinh viên")));
                onView(withId(R.id.edtMaSv)).perform(replaceText(PREFIX + "123456"), closeSoftKeyboard());
                onView(withId(R.id.btnLuu)).perform(click());
                onView(withId(R.id.edtHoTen)).check(matches(hasErrorText("Chưa nhập họ tên")));
                onView(withId(R.id.edtHoTen)).perform(replaceText("Nguyễn, \"An\""), closeSoftKeyboard());
                onView(withId(R.id.edtDiem)).perform(replaceText("11"), closeSoftKeyboard());
                onView(withId(R.id.btnLuu)).perform(click());
                onView(withId(R.id.edtDiem)).check(matches(hasErrorText("Điểm phải nằm trong khoảng 0–10")));
                onView(withId(R.id.edtDiem)).perform(replaceText("-1"),closeSoftKeyboard());
                onView(withId(R.id.edtDiem)).check(matches(withText("-1")));
                onView(withId(R.id.btnLuu)).perform(click());
                onView(withId(R.id.edtDiem)).check(matches(hasErrorText("Điểm phải nằm trong khoảng 0–10")));
                onView(withId(R.id.edtDiem)).perform(replaceText("8.5"), closeSoftKeyboard());
                onView(withId(R.id.edtEmail)).perform(replaceText("not-an-email"), closeSoftKeyboard());
                onView(withId(R.id.btnLuu)).perform(click());
                onView(withId(R.id.edtEmail)).check(matches(hasErrorText("Email phải có ký tự @")));
                onView(withId(R.id.edtEmail)).perform(replaceText("an@example.com"), closeSoftKeyboard());
                onView(withId(R.id.btnLuu)).perform(click());
            }
            assertEquals("Nguyễn, \"An\"", dao.danhSach(PREFIX, SinhVienDao.SX_MA_SV).get(0).getHoTen());
            try (ActivityScenario<FormActivity> s=ActivityScenario.launch(FormActivity.class)) {
                onView(withId(R.id.edtMaSv)).perform(replaceText(PREFIX+"123456"),closeSoftKeyboard());
                onView(withId(R.id.edtHoTen)).perform(replaceText("Trùng mã"),closeSoftKeyboard());
                onView(withId(R.id.btnLuu)).perform(click());
                onView(withId(R.id.edtMaSv)).check(matches(hasErrorText("Mã sinh viên này đã tồn tại")));
                assertEquals(1,dao.danhSach(PREFIX,SinhVienDao.SX_MA_SV).size());
            }
            try (ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class)) {
                s.onActivity(a -> {
                    a.onOptionsItemSelected(((Toolbar)a.findViewById(R.id.toolbar)).getMenu().findItem(R.id.action_export_csv));
                    java.io.File dir = a.getExternalFilesDir(null);
                    if (dir == null) dir = a.getFilesDir();
                    try {
                        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                        try (java.io.FileInputStream in = new java.io.FileInputStream(new java.io.File(dir,"sinh_vien.csv"))) {
                            byte[] buffer = new byte[4096]; int count;
                            while ((count = in.read(buffer)) != -1) out.write(buffer,0,count);
                        }
                        String csv = out.toString("UTF-8");
                        assertTrue(csv.startsWith("\uFEFFMSSV"));
                        assertTrue(csv.contains("\"Nguyễn, \"\"An\"\"\""));
                        assertTrue(csv.contains("an@example.com"));
                    } catch (java.io.IOException e) { throw new AssertionError(e); }
                });
            }
        } finally { clean(dao); dao.dong(); }
    }
    @Test public void sortFilterUndoAndRecreate() {
        SinhVienDao dao=dao(); clean(dao);
        SinhVien low = new SinhVien(PREFIX+"001", "An kiểm thử", "LAB", 2, null);
        SinhVien high = new SinhVien(PREFIX+"002", "Z kiểm thử", "LAB", 9, "z@example.com");
        dao.themMoi(low); dao.themMoi(high);
        try (ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)) {
            s.onActivity(a -> {
                android.view.Menu menu=((Toolbar)a.findViewById(R.id.toolbar)).getMenu();
                menu.findItem(R.id.action_tim).expandActionView();
                SearchView search=(SearchView)menu.findItem(R.id.action_tim).getActionView();
                search.setQuery("'",false);
                assertEquals(0,((RecyclerView)a.findViewById(R.id.rvSinhVien)).getAdapter().getItemCount());
                search.setQuery(PREFIX,false); search.clearFocus();
            });
            onView(withId(androidx.appcompat.R.id.search_src_text)).perform(closeSoftKeyboard());
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            android.os.SystemClock.sleep(500);
            java.util.concurrent.atomic.AtomicBoolean showing = new java.util.concurrent.atomic.AtomicBoolean();
            for (int attempt=0;attempt<3&&!showing.get();attempt++) {
                onView(withContentDescription(androidx.appcompat.R.string.abc_action_menu_overflow_description)).perform(click());
                android.os.SystemClock.sleep(500);
                s.onActivity(a->showing.set(((Toolbar)a.findViewById(R.id.toolbar)).isOverflowMenuShowing()));
            }
            assertTrue("Popup menu phải mở trước khi chọn",showing.get());
            onView(withText(R.string.sap_xep)).perform(click());
            onView(withText(R.string.sx_theo_diem)).perform(click());
            s.recreate();
            onView(withText("Z kiểm thử")).check(matches(isDisplayed()));
            s.onActivity(a -> {
                RecyclerView rv=a.findViewById(R.id.rvSinhVien);
                assertEquals(2,rv.getAdapter().getItemCount());
                TextView first=rv.findViewHolderForAdapterPosition(0).itemView.findViewById(R.id.tvHoTen);
                assertEquals("Z kiểm thử",first.getText().toString());
                a.onBamGiu(high);
            });
            onView(withId(android.R.id.button1)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            assertTrue(dao.danhSach(high.getMaSv(),SinhVienDao.SX_MA_SV).isEmpty());
            onView(withText(R.string.hoan_tac)).perform(click());
            java.util.List<SinhVien> restored=dao.danhSach(high.getMaSv(),SinhVienDao.SX_MA_SV);
            assertEquals(1,restored.size());
            SinhVien undo=restored.get(0);
            // Theo đề: hoàn tác chèn lại nội dung, SQLite cấp ID mới.
            assertTrue(undo.getId()>0);
            assertEquals(high.getMaSv(),undo.getMaSv());
            assertEquals(high.getHoTen(),undo.getHoTen());
            assertEquals(high.getLop(),undo.getLop());
            assertEquals(high.getDiem(),undo.getDiem(),0.0);
            assertEquals(high.getEmail(),undo.getEmail());
        } finally { clean(dao); dao.dong(); }
    }
    @Test public void cancelThenDeleteAllPersistsEmpty() {
        android.content.Context ctx=ApplicationProvider.getApplicationContext();
        org.junit.Assume.assumeTrue("Xóa hết chỉ chạy trên package thử riêng",ctx.getPackageName().endsWith(".remaining"));
        SinhVienDao dao=dao();
        if(dao.dem()==0) dao.themMoi(new SinhVien(PREFIX+"EMPTY", "Bản ghi thử", "LAB", 5, null));
        int before=dao.dem();
        try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)) {
            s.onActivity(a->a.onOptionsItemSelected(((Toolbar)a.findViewById(R.id.toolbar)).getMenu().findItem(R.id.action_xoa_het)));
            onView(withId(android.R.id.button2)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            assertEquals(before,dao.dem());
            s.onActivity(a->a.onOptionsItemSelected(((Toolbar)a.findViewById(R.id.toolbar)).getMenu().findItem(R.id.action_xoa_het)));
            onView(withId(android.R.id.button1)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            assertEquals(0,dao.dem());
            s.recreate();
            s.onActivity(a->assertEquals(0,((RecyclerView)a.findViewById(R.id.rvSinhVien)).getAdapter().getItemCount()));
        } finally { dao.dong(); }
        SinhVienDao reopened=dao();
        try { assertEquals(0,reopened.dem()); } finally { reopened.dong(); }
    }
    @Test public void editKeepsCodeAndRejectsOtherCode() {
        SinhVienDao dao=dao();clean(dao);
        SinhVien first=new SinhVien(PREFIX+"EDIT1","Tên cũ","LAB",6,null);
        SinhVien other=new SinhVien(PREFIX+"EDIT2","Tên khác","LAB",7,null);
        dao.themMoi(first);dao.themMoi(other);
        try {
            try(ActivityScenario<FormActivity> s=ActivityScenario.launch(FormActivity.intentSua(ApplicationProvider.getApplicationContext(),first))) {
                onView(withId(R.id.edtHoTen)).perform(replaceText("Tên đã sửa"),closeSoftKeyboard());
                onView(withId(R.id.btnLuu)).perform(click());
            }
            SinhVien changed=dao.layTheoId(first.getId());
            assertEquals("Tên đã sửa",changed.getHoTen());assertEquals(first.getMaSv(),changed.getMaSv());
            try(ActivityScenario<FormActivity> s=ActivityScenario.launch(FormActivity.intentSua(ApplicationProvider.getApplicationContext(),changed))) {
                onView(withId(R.id.edtMaSv)).perform(replaceText(other.getMaSv()),closeSoftKeyboard());
                onView(withId(R.id.btnLuu)).perform(click());
                onView(withId(R.id.edtMaSv)).check(matches(hasErrorText("Mã sinh viên này đã tồn tại")));
            }
            assertEquals(first.getMaSv(),dao.layTheoId(first.getId()).getMaSv());
            assertEquals("Tên khác",dao.layTheoId(other.getId()).getHoTen());
            dao.dong();dao=dao();assertEquals("Tên đã sửa",dao.layTheoId(first.getId()).getHoTen());
        } finally {clean(dao);dao.dong();}
    }
}
