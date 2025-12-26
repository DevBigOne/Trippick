import { createRouter, createWebHistory, type NavigationGuard } from "vue-router";
import { useUserStore } from "@/stores/user";
import { useNotificationStore } from "@/stores/notification";

import HomePage from "../views/HomePage.vue";
import MyPlans from "../views/Planner/MyPlans.vue";
import PlannerEditor from "../views/Planner/PlannerEditor.vue";
import CommunityPage from "../views/CommunityPage.vue";
import MyPage from "../views/MyPage.vue";
import NoticePage from "../views/NoticePage.vue";
import UserGuidePage from "../views/UserGuidePage.vue";

// '경비원' 역할을 하는 네비게이션 가드 함수 (정의를 최상단으로)
const requireAuth: NavigationGuard = (_to, _from, next) => {
  const userStore = useUserStore();
  if (!userStore.isLoggedIn) {
    const notificationStore = useNotificationStore();
    notificationStore.show("로그인 필요", "로그인이 필요한 서비스입니다.");
    next({ name: "home" });
  } else {
    next();
  }
};

// 관리자 권한 확인 가드
const requireAdmin: NavigationGuard = (_to, _from, next) => {
  const userStore = useUserStore();
  if (!userStore.isLoggedIn || !userStore.isAdmin) {
    const notificationStore = useNotificationStore();
    notificationStore.show("권한 없음", "관리자만 접근 가능한 페이지입니다.");
    next({ name: "home" });
  } else {
    next();
  }
};

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: "/",
      name: "home",
      component: HomePage,
    },
    {
      path: "/admin",
      name: "admin",
      component: () => import("../views/AdminDashboard.vue"),
      beforeEnter: requireAdmin,
    },
    {
      path: "/planner",
      name: "planner",
      component: MyPlans,
      beforeEnter: requireAuth,
    },
    {
      path: "/planner/create",
      name: "planner-gateway",
      component: () => import("../views/Planner/PlannerGateway.vue"),
      beforeEnter: requireAuth,
    },
    {
      path: "/planner/:id",
      name: "planner-editor",
      component: PlannerEditor,
      beforeEnter: requireAuth,
    },
    {
      path: "/community",
      name: "community",
      component: CommunityPage,
    },
    {
      path: "/plans/:id",
      name: "TravelPlanDetail",
      component: () => import("../views/TravelPlanDetailPage.vue"),
    },
    {
      path: "/mypage",
      name: "MyPage",
      component: MyPage,
      beforeEnter: requireAuth,
    },
    {
      path: "/notices",
      name: "NoticePage",
      component: NoticePage,
    },
    {
      path: "/guide",
      name: "UserGuidePage",
      component: UserGuidePage,
    },
  ],
  scrollBehavior(_to, _from, savedPosition) {
    if (savedPosition) {
      return savedPosition;
    } else {
      return { top: 0, behavior: "smooth" };
    }
  },
});

export default router;