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

// '경비원' 역할을 하는 네비게이션 가드 함수
const requireAuth: NavigationGuard = (_to, _from, next) => {
  const userStore = useUserStore();
  
  // 조건: 로그인 했는가?
  if (!userStore.isLoggedIn) {
    // 조건 불충족 시: 알림을 띄우고 홈으로 리디렉션
    const notificationStore = useNotificationStore();
    notificationStore.show("인증 필요", "로그인이 필요한 서비스입니다.");
    next({ name: "home" }); // 홈 페이지로 보냄
  } else {
    // 조건 충족 시: 원래 가려던 페이지로 보내줌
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
      path: "/planner",
      name: "planner",
      component: MyPlans,
      beforeEnter: requireAuth, // 경비원 배치
    },
    {
      path: "/planner/:id",
      name: "planner-editor",
      component: PlannerEditor,
      beforeEnter: requireAuth, // 경비원 배치
    },
    {
      path: "/community",
      name: "community",
      component: CommunityPage,
    },
    {
      path: "/community/:id",
      name: "TravelPlanDetail",
      component: () => import("../views/TravelPlanDetailPage.vue"),
    },
    {
      path: "/mypage",
      name: "MyPage",
      component: MyPage,
      beforeEnter: requireAuth, // 마이페이지에도 경비원 배치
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
