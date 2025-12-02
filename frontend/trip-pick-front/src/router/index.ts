import { createRouter, createWebHistory } from "vue-router";
import HomePage from "../views/HomePage.vue";
import MyPlans from "../views/Planner/MyPlans.vue";
import PlannerEditor from "../views/Planner/PlannerEditor.vue";
import CommunityPage from "../views/CommunityPage.vue";
import MyPage from "../views/MyPage.vue";
import NoticePage from "../views/NoticePage.vue";
import UserGuidePage from "../views/UserGuidePage.vue";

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
    },
    {
      path: "/planner/:id",
      name: "planner-editor",
      component: PlannerEditor,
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
