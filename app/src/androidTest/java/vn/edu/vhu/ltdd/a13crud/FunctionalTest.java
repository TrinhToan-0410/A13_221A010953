package vn.edu.vhu.ltdd.a13crud;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
public class FunctionalTest {
 @Test public void studentIdAllowsLetters() {
  try(ActivityScenario<FormActivity> s=ActivityScenario.launch(FormActivity.class)) {
   onView(withId(R.id.edtMaSv)).perform(typeText("221A010953"),closeSoftKeyboard());
   onView(withId(R.id.edtMaSv)).check(matches(withText("221A010953")));
  }
 }
 @Test public void searchSurvivesRecreate() {
  try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)) {
   s.onActivity(a->{
    android.view.Menu menu=((androidx.appcompat.widget.Toolbar)a.findViewById(R.id.toolbar)).getMenu();
    menu.findItem(R.id.action_tim).expandActionView();
    ((androidx.appcompat.widget.SearchView)menu.findItem(R.id.action_tim).getActionView()).setQuery("7941886949",false);
   });
   s.recreate();
   s.onActivity(a->{
    android.view.Menu menu=((androidx.appcompat.widget.Toolbar)a.findViewById(R.id.toolbar)).getMenu();
    assertEquals("7941886949",((androidx.appcompat.widget.SearchView)menu.findItem(R.id.action_tim).getActionView()).getQuery().toString());
    assertEquals(1,((androidx.recyclerview.widget.RecyclerView)a.findViewById(R.id.rvSinhVien)).getAdapter().getItemCount());
   });
  }
 }
 @Test public void csvContainsMigratedSeed() {
  try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)) {
   s.onActivity(a->{
    android.view.Menu menu=new androidx.appcompat.widget.PopupMenu(a,a.findViewById(R.id.main)).getMenu();
    a.onOptionsItemSelected(menu.add(0,R.id.action_export_csv,0,"CSV"));
    java.io.File dir=a.getExternalFilesDir(null);if(dir==null)dir=a.getFilesDir();
    java.io.File file=new java.io.File(dir,"sinh_vien.csv");assertTrue(file.exists());
    try(java.io.FileInputStream in=new java.io.FileInputStream(file);java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()){
     byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
     String csv=out.toString("UTF-8");assertTrue(csv.contains("7941886949"));assertTrue(csv.contains("Kiem thu A12"));
    }catch(java.io.IOException e){throw new AssertionError(e);}
   });
  }
 }
 @Test public void migratedRecordCanEditEmail() {
  SinhVienDao dao=new SinhVienDao(ApplicationProvider.getApplicationContext());
  SinhVien seed=dao.danhSach("7941886949",SinhVienDao.SX_HO_TEN).get(0);
  try {
   assertEquals("Kiem thu A12",seed.getHoTen());assertEquals(8.5,seed.getDiem(),0);
   try(ActivityScenario<FormActivity> s=ActivityScenario.launch(FormActivity.intentSua(ApplicationProvider.getApplicationContext(),seed))) {
    onView(withId(R.id.edtEmail)).perform(replaceText("lab-test@example.com"),closeSoftKeyboard());
    onView(withId(R.id.btnLuu)).perform(click());
   }
   assertEquals("lab-test@example.com",dao.layTheoId(seed.getId()).getEmail());
   seed.setEmail(null); assertEquals(1,dao.capNhat(seed));
  } finally {dao.dong();}
 }
 @Test public void daoCreateSearchUpdateDelete() {
  SinhVienDao dao=new SinhVienDao(ApplicationProvider.getApplicationContext());
  SinhVien sv=new SinhVien("TEST_A13_"+System.currentTimeMillis(),"Test CRUD","LAB",7.5,"lab@example.com");
  try {
   assertTrue(dao.themMoi(sv)>0);
   assertEquals(1,dao.danhSach(sv.getMaSv(),SinhVienDao.SX_MA_SV).size());
   assertTrue(dao.trungMaSv(sv.getMaSv(),-1));
   sv.setDiem(9);assertEquals(1,dao.capNhat(sv));
   assertEquals(9,dao.layTheoId(sv.getId()).getDiem(),0);
   assertEquals(1,dao.xoa(sv.getId()));assertNull(dao.layTheoId(sv.getId()));
  } finally {if(sv.getId()>0)dao.xoa(sv.getId());dao.dong();}
 }
}
