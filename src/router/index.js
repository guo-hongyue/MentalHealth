import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('../views/HomeView.vue')
    },
    // ================== 学生端 ==================
    {
      path: '/layout',
      component: () => import('../views/LayoutView.vue'),
      redirect: '/scale-list',
      children: [
        { path: '/scale-list', component: () => import('../views/ScaleListView.vue') },
        { path: '/exam', component: () => import('../views/ExamView.vue') },
        { path: '/history', component: () => import('../views/HistoryView.vue') },
        // 👇 学生端的科普列表和详情页，必须放在学生的 Layout 里面
        { path: '/article/list', component: () => import('../views/article/ArticleList.vue') },
        { path: '/article-detail', component: () => import('../views/article/ArticleDetail.vue') },
        { path: '/personal',component: () => import('../views/PersonalCenter.vue')},
        { path: '/appointment/apply', component: () => import('../views/appointment/StudentAppointment.vue') },


      ]
    },
    // ================== 教师端 ==================
    {
      path: '/teacher',
      component: () => import('../views/TeacherLayout.vue'),
      redirect: '/teacher/dashboard', // 进老师端默认跳到大屏
      children: [
        {
          path: '/teacher/dashboard', 
          name: 'teacherDashboard',
          component: () => import('../views/teacher/DashboardView.vue')
        },
        {
          path: '/teacher/scale',
          name: 'teacherScale',
          component: () => import('../views/TeacherScaleManage.vue')
        },
        { path: '/teacher/appointment', 
          component: () => import('../views/teacher/TeacherAppointmentManage.vue') 
        },
        {
          path: '/teacher/student',
          name: 'teacherStudent',
          component: () => import('../views/TeacherStudentManage.vue')
        },
        // 👇 教师发文章的管理页（注意根据你的截图，它在 teacher 文件夹下）
        {
          path: 'article',
          component: () => import('../views/teacher/TeacherArticleManage.vue')
        }
      ]
    },
    // ================== 管理员端 ==================
    {
      path: '/admin/users',
      name: 'adminUsers',
      component: () => import('../views/AdminUserManage.vue')
    }
  ]
})

export default router