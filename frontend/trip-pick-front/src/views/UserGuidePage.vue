<script setup lang="ts">
import {
  BookOpen,
  Map,
  Users,
  Bell,
  ChevronRight,
  CheckCircle,
  Star,
  MessageCircle,
  Share2,
  FolderPlus,
  Calendar,
  MapPin,
  DollarSign,
  Image,
  Pencil,
  Trash2,
} from "lucide-vue-next";

const handleContextMenu = (e: MouseEvent) => {
  e.preventDefault();
};

const handleDragStart = (e: DragEvent) => {
  e.preventDefault();
};
</script>

<template>
  <div
    class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 select-none"
    @contextmenu="handleContextMenu"
    @dragstart="handleDragStart"
  >
    <!-- Header -->
    <div class="mb-8">
      <div class="flex items-center gap-3 mb-4">
        <div
          class="w-12 h-12 bg-gradient-to-br from-blue-500 to-purple-600 rounded-xl flex items-center justify-center"
        >
          <BookOpen class="w-6 h-6 text-white" />
        </div>
        <div>
          <h1
            class="text-3xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent"
          >
            사용 가이드
          </h1>
          <p class="text-sm text-gray-600">
            TripPick을 쉽게 사용하는 방법을 알려드립니다
          </p>
        </div>
      </div>
    </div>

    <!-- Quick Navigation -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-8">
      <a href="#planner-guide" class="group block">
        <div
          class="bg-white border-2 rounded-lg hover:border-blue-500 transition-all cursor-pointer p-6 shadow-sm hover:shadow-md"
        >
          <div class="flex items-center gap-3">
            <div
              class="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center group-hover:bg-blue-500 transition-colors"
            >
              <Map
                class="w-6 h-6 text-blue-600 group-hover:text-white transition-colors"
              />
            </div>
            <div>
              <h3 class="font-semibold">여행 플래너</h3>
              <p class="text-sm text-gray-600">작성하는 법</p>
            </div>
          </div>
        </div>
      </a>

      <a href="#community-guide" class="group block">
        <div
          class="bg-white border-2 rounded-lg hover:border-purple-500 transition-all cursor-pointer p-6 shadow-sm hover:shadow-md"
        >
          <div class="flex items-center gap-3">
            <div
              class="w-12 h-12 bg-purple-100 rounded-lg flex items-center justify-center group-hover:bg-purple-500 transition-colors"
            >
              <Users
                class="w-6 h-6 text-purple-600 group-hover:text-white transition-colors"
              />
            </div>
            <div>
              <h3 class="font-semibold">커뮤니티</h3>
              <p class="text-sm text-gray-600">활용하는 법</p>
            </div>
          </div>
        </div>
      </a>

      <a href="#notice-guide" class="group block">
        <div
          class="bg-white border-2 rounded-lg hover:border-orange-500 transition-all cursor-pointer p-6 shadow-sm hover:shadow-md"
        >
          <div class="flex items-center gap-3">
            <div
              class="w-12 h-12 bg-orange-100 rounded-lg flex items-center justify-center group-hover:bg-orange-500 transition-colors"
            >
              <Bell
                class="w-6 h-6 text-orange-600 group-hover:text-white transition-colors"
              />
            </div>
            <div>
              <h3 class="font-semibold">공지사항</h3>
              <p class="text-sm text-gray-600">확인하는 법</p>
            </div>
          </div>
        </div>
      </a>
    </div>

    <!-- Planner Guide -->
    <div id="planner-guide" class="mb-12">
      <div class="bg-white rounded-lg border-0 shadow-lg overflow-hidden">
        <div class="bg-gradient-to-r from-blue-50 to-blue-100 p-6">
          <div class="flex items-center gap-3">
            <div
              class="w-10 h-10 bg-blue-500 rounded-lg flex items-center justify-center"
            >
              <Map class="w-5 h-5 text-white" />
            </div>
            <h2 class="text-2xl font-bold">여행 플래너 작성하는 법</h2>
          </div>
        </div>
        <div class="p-6">
          <div class="space-y-6">
            <!-- Step 1 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-8 h-8 bg-blue-500 text-white rounded-full flex items-center justify-center font-bold"
                >
                  1
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">플래너 페이지로 이동</h3>
                <p class="text-gray-700 mb-3">
                  상단 네비게이션에서
                  <span
                    class="bg-blue-100 text-blue-700 inline-flex items-center gap-1 px-2 py-0.5 rounded text-sm font-medium"
                  >
                    <Map class="w-3 h-3" />
                    여행 플래너
                  </span>
                  버튼을 클릭하세요.
                </p>
              </div>
            </div>

            <!-- Step 2 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-8 h-8 bg-blue-500 text-white rounded-full flex items-center justify-center font-bold"
                >
                  2
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">여행 정보 입력</h3>
                <div class="bg-gray-50 p-4 rounded-lg space-y-2 mb-3">
                  <div class="flex items-center gap-2">
                    <CheckCircle class="w-4 h-4 text-green-600" />
                    <span class="text-sm">여행 제목 (예: 제주도 3박 4일)</span>
                  </div>
                  <div class="flex items-center gap-2">
                    <CheckCircle class="w-4 h-4 text-green-600" />
                    <span class="text-sm">여행 날짜 선택</span>
                  </div>
                  <div class="flex items-center gap-2">
                    <CheckCircle class="w-4 h-4 text-green-600" />
                    <span class="text-sm">여행 설명 (선택사항)</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- Step 3 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-8 h-8 bg-blue-500 text-white rounded-full flex items-center justify-center font-bold"
                >
                  3
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">장소 블록 추가</h3>
                <p class="text-gray-700 mb-3">
                  <span
                    class="bg-green-100 text-green-700 inline-flex items-center gap-1 px-2 py-0.5 rounded text-sm font-medium"
                  >
                    + 장소 추가
                  </span>
                  버튼을 클릭하여 방문할 장소를 추가하세요.
                </p>
                <div class="bg-blue-50 p-4 rounded-lg space-y-3">
                  <div class="flex items-start gap-2">
                    <MapPin class="w-5 h-5 text-blue-600 mt-0.5" />
                    <div>
                      <p class="font-medium">위치 정보</p>
                      <p class="text-sm text-gray-600">
                        방문할 장소의 이름과 주소를 입력하세요
                      </p>
                    </div>
                  </div>
                  <div class="flex items-start gap-2">
                    <DollarSign class="w-5 h-5 text-blue-600 mt-0.5" />
                    <div>
                      <p class="font-medium">예상 예산 (₩)</p>
                      <p class="text-sm text-gray-600">
                        해당 장소에서 예상되는 비용을 입력하세요
                      </p>
                    </div>
                  </div>
                  <div class="flex items-start gap-2">
                    <Calendar class="w-5 h-5 text-blue-600 mt-0.5" />
                    <div>
                      <p class="font-medium">시간 정보</p>
                      <p class="text-sm text-gray-600">
                        방문 예정 시간을 설정하세요
                      </p>
                    </div>
                  </div>
                  <div class="flex items-start gap-2">
                    <Image class="w-5 h-5 text-blue-600 mt-0.5" />
                    <div>
                      <p class="font-medium">사진 추가</p>
                      <p class="text-sm text-gray-600">
                        장소의 사진을 업로드할 수 있습니다
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- Step 4 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-8 h-8 bg-blue-500 text-white rounded-full flex items-center justify-center font-bold"
                >
                  4
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">장소 블록 관리</h3>
                <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
                  <div class="bg-gray-50 p-3 rounded-lg">
                    <div class="flex items-center gap-2 mb-2">
                      <Pencil class="w-4 h-4 text-blue-600" />
                      <span class="font-medium">수정</span>
                    </div>
                    <p class="text-sm text-gray-600">
                      각 블록의 정보를 언제든지 수정할 수 있습니다
                    </p>
                  </div>
                  <div class="bg-gray-50 p-3 rounded-lg">
                    <div class="flex items-center gap-2 mb-2">
                      <Trash2 class="w-4 h-4 text-red-600" />
                      <span class="font-medium">삭제</span>
                    </div>
                    <p class="text-sm text-gray-600">
                      불필요한 블록은 삭제 버튼으로 제거하세요
                    </p>
                  </div>
                </div>
              </div>
            </div>

            <!-- Step 5 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-8 h-8 bg-blue-500 text-white rounded-full flex items-center justify-center font-bold"
                >
                  5
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">저장 및 공유</h3>
                <p class="text-gray-700 mb-3">
                  여행 계획이 완성되면
                  <span
                    class="bg-purple-100 text-purple-700 px-2 py-0.5 rounded text-sm font-medium"
                    >저장</span
                  >
                  버튼을 클릭하세요. 커뮤니티에 공유하여 다른 사용자들과 함께
                  즐길 수도 있습니다!
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Community Guide -->
    <div id="community-guide" class="mb-12">
      <div class="bg-white rounded-lg border-0 shadow-lg overflow-hidden">
        <div class="bg-gradient-to-r from-purple-50 to-purple-100 p-6">
          <div class="flex items-center gap-3">
            <div
              class="w-10 h-10 bg-purple-500 rounded-lg flex items-center justify-center"
            >
              <Users class="w-5 h-5 text-white" />
            </div>
            <h2 class="text-2xl font-bold">커뮤니티 활용하는 법</h2>
          </div>
        </div>
        <div class="p-6">
          <div class="space-y-6">
            <!-- Community Feature 1 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-10 h-10 bg-purple-100 rounded-lg flex items-center justify-center"
                >
                  <Share2 class="w-5 h-5 text-purple-600" />
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">여행 계획 공유하기</h3>
                <p class="text-gray-700 mb-3">
                  내가 만든 멋진 여행 계획을 커뮤니티에 공유하세요. 다른
                  여행자들에게 영감을 줄 수 있습니다!
                </p>
                <div class="bg-purple-50 p-4 rounded-lg">
                  <p class="text-sm text-gray-700">
                    <strong>공유 방법:</strong> 플래너에서 저장 후 "커뮤니티에
                    공유" 버튼을 클릭하면 게시됩니다.
                  </p>
                </div>
              </div>
            </div>

            <!-- Community Feature 2 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-10 h-10 bg-purple-100 rounded-lg flex items-center justify-center"
                >
                  <FolderPlus class="w-5 h-5 text-purple-600" />
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">
                  Fork 기능 (여행 계획 가져오기)
                </h3>
                <p class="text-gray-700 mb-3">
                  마음에 드는 여행 계획을 내 플래너로 가져와서 수정할 수
                  있습니다. GitHub의 Fork처럼 쉽게!
                </p>
                <div class="bg-purple-50 p-4 rounded-lg space-y-2">
                  <div class="flex items-center gap-2">
                    <ChevronRight class="w-4 h-4 text-purple-600" />
                    <span class="text-sm">커뮤니티에서 여행 계획 선택</span>
                  </div>
                  <div class="flex items-center gap-2">
                    <ChevronRight class="w-4 h-4 text-purple-600" />
                    <span class="text-sm">
                      <span
                        class="bg-blue-100 text-blue-700 px-2 py-0.5 rounded text-xs font-medium"
                        >Fork</span
                      >
                      버튼 클릭
                    </span>
                  </div>
                  <div class="flex items-center gap-2">
                    <ChevronRight class="w-4 h-4 text-purple-600" />
                    <span class="text-sm">내 플래너에 자동으로 복사됨</span>
                  </div>
                  <div class="flex items-center gap-2">
                    <ChevronRight class="w-4 h-4 text-purple-600" />
                    <span class="text-sm"
                      >자유롭게 수정하여 나만의 계획 완성!</span
                    >
                  </div>
                </div>
              </div>
            </div>

            <!-- Community Feature 3 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-10 h-10 bg-purple-100 rounded-lg flex items-center justify-center"
                >
                  <Star class="w-5 h-5 text-purple-600" />
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">좋아요 & 댓글</h3>
                <p class="text-gray-700 mb-3">
                  멋진 여행 계획에 좋아요를 누르고, 댓글로 소통하세요!
                </p>
                <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
                  <div class="bg-gray-50 p-3 rounded-lg">
                    <div class="flex items-center gap-2 mb-1">
                      <Star class="w-4 h-4 text-yellow-500 fill-yellow-500" />
                      <span class="font-medium">좋아요</span>
                    </div>
                    <p class="text-sm text-gray-600">
                      마음에 드는 계획에 좋아요를 눌러주세요
                    </p>
                  </div>
                  <div class="bg-gray-50 p-3 rounded-lg">
                    <div class="flex items-center gap-2 mb-1">
                      <MessageCircle class="w-4 h-4 text-blue-500" />
                      <span class="font-medium">댓글</span>
                    </div>
                    <p class="text-sm text-gray-600">
                      여행 팁이나 질문을 공유하세요
                    </p>
                  </div>
                </div>
              </div>
            </div>

            <!-- Community Feature 4 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-10 h-10 bg-purple-100 rounded-lg flex items-center justify-center"
                >
                  <Users class="w-5 h-5 text-purple-600" />
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">협업 기능</h3>
                <p class="text-gray-700 mb-3">
                  친구들을 초대하여 함께 여행 계획을 작성할 수 있습니다.
                </p>
                <div class="bg-purple-50 p-4 rounded-lg">
                  <p class="text-sm text-gray-700">
                    플래너에서 "협업자 초대" 버튼을 클릭하고, 친구의 이메일을
                    입력하면 함께 편집할 수 있습니다.
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Notice Guide -->
    <div id="notice-guide" class="mb-12">
      <div class="bg-white rounded-lg border-0 shadow-lg overflow-hidden">
        <div class="bg-gradient-to-r from-orange-50 to-orange-100 p-6">
          <div class="flex items-center gap-3">
            <div
              class="w-10 h-10 bg-orange-500 rounded-lg flex items-center justify-center"
            >
              <Bell class="w-5 h-5 text-white" />
            </div>
            <h2 class="text-2xl font-bold">공지사항 확인하는 법</h2>
          </div>
        </div>
        <div class="p-6">
          <div class="space-y-6">
            <!-- Notice Feature 1 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-8 h-8 bg-orange-500 text-white rounded-full flex items-center justify-center font-bold"
                >
                  1
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">공지사항 페이지 접근</h3>
                <p class="text-gray-700 mb-3">
                  페이지 하단 푸터에서
                  <span
                    class="bg-orange-100 text-orange-700 px-2 py-0.5 rounded text-sm font-medium"
                    >공지사항</span
                  >
                  링크를 클릭하여 접근할 수 있습니다.
                </p>
              </div>
            </div>

            <!-- Notice Feature 2 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-8 h-8 bg-orange-500 text-white rounded-full flex items-center justify-center font-bold"
                >
                  2
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">공지사항 종류</h3>
                <div class="grid grid-cols-2 md:grid-cols-5 gap-3">
                  <div class="bg-blue-50 p-3 rounded-lg text-center">
                    <span
                      class="bg-blue-100 text-blue-700 mb-2 inline-block px-2 py-0.5 rounded text-xs font-medium"
                      >업데이트</span
                    >
                    <p class="text-xs text-gray-600">새로운 기능 안내</p>
                  </div>
                  <div class="bg-red-50 p-3 rounded-lg text-center">
                    <span
                      class="bg-red-100 text-red-700 mb-2 inline-block px-2 py-0.5 rounded text-xs font-medium"
                      >점검</span
                    >
                    <p class="text-xs text-gray-600">서버 점검 공지</p>
                  </div>
                  <div class="bg-purple-50 p-3 rounded-lg text-center">
                    <span
                      class="bg-purple-100 text-purple-700 mb-2 inline-block px-2 py-0.5 rounded text-xs font-medium"
                      >이벤트</span
                    >
                    <p class="text-xs text-gray-600">이벤트 소식</p>
                  </div>
                  <div class="bg-green-50 p-3 rounded-lg text-center">
                    <span
                      class="bg-green-100 text-green-700 mb-2 inline-block px-2 py-0.5 rounded text-xs font-medium"
                      >안내</span
                    >
                    <p class="text-xs text-gray-600">일반 안내사항</p>
                  </div>
                  <div class="bg-orange-50 p-3 rounded-lg text-center">
                    <span
                      class="bg-orange-100 text-orange-700 mb-2 inline-block px-2 py-0.5 rounded text-xs font-medium"
                      >긴급</span
                    >
                    <p class="text-xs text-gray-600">긴급 공지</p>
                  </div>
                </div>
              </div>
            </div>

            <!-- Notice Feature 3 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-8 h-8 bg-orange-500 text-white rounded-full flex items-center justify-center font-bold"
                >
                  3
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">
                  고정 공지 & 일반 공지
                </h3>
                <div class="bg-orange-50 p-4 rounded-lg space-y-2">
                  <div class="flex items-start gap-2">
                    <span
                      class="bg-orange-100 text-orange-700 mt-0.5 px-2 py-0.5 rounded text-xs font-medium"
                      >고정</span
                    >
                    <div>
                      <p class="font-medium">고정 공지</p>
                      <p class="text-sm text-gray-600">
                        중요한 공지는 목록 상단에 고정되어 표시됩니다
                      </p>
                    </div>
                  </div>
                  <div class="flex items-start gap-2">
                    <span
                      class="bg-blue-100 text-blue-700 mt-0.5 px-2 py-0.5 rounded text-xs font-medium"
                      >일반</span
                    >
                    <div>
                      <p class="font-medium">일반 공지</p>
                      <p class="text-sm text-gray-600">
                        최신 공지부터 순서대로 표시됩니다
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- Notice Feature 4 -->
            <div class="flex gap-4">
              <div class="flex-shrink-0">
                <div
                  class="w-8 h-8 bg-orange-500 text-white rounded-full flex items-center justify-center font-bold"
                >
                  4
                </div>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-lg mb-2">검색 및 필터</h3>
                <p class="text-gray-700 mb-3">
                  검색창을 이용하여 원하는 공지를 빠르게 찾거나, 카테고리별로
                  필터링할 수 있습니다.
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Help Section -->
    <div
      class="bg-gradient-to-r from-blue-50 to-purple-50 rounded-lg border-2 border-blue-200 p-6"
    >
      <div class="text-center">
        <h3 class="text-xl font-semibold mb-2">더 궁금한 점이 있으신가요?</h3>
        <p class="text-gray-700 mb-4">TripPick 팀이 언제든지 도와드립니다!</p>
        <div
          class="flex flex-col sm:flex-row gap-3 justify-center items-center"
        >
          <span
            class="bg-blue-100 text-blue-700 px-4 py-2 rounded-full font-medium"
          >
            📧 2025trippick@gmail.com
          </span>
        </div>
      </div>
    </div>
  </div>
</template>
