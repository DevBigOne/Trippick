// 여행 계획 태그 데이터

export interface TagCategory {
  category: string;
  icon: string;
  tags: string[];
}

// 한국 지역 태그
export const KOREA_REGION_TAGS: TagCategory = {
  category: "국내 지역",
  icon: "🇰🇷",
  tags: [
    // 특별시/광역시
    "서울",
    "부산",
    "대구",
    "인천",
    "광주",
    "대전",
    "울산",
    "세종",

    // 도
    "경기",
    "강원",
    "충북",
    "충남",
    "전북",
    "전남",
    "경북",
    "경남",
    "제주",

    // 주요 관광지
    "서울 강남",
    "서울 홍대",
    "서울 명동",
    "서울 한강",
    "부산 해운대",
    "부산 광안리",
    "제주 서귀포",
    "제주 제주시",
    "강릉",
    "속초",
    "여수",
    "전주",
    "경주",
    "통영",
    "가평",
    "춘천",
    "남해",
    "거제",
    "안동",
    "포항",
  ],
};

// 여행 테마 태그
export const THEME_TAGS: TagCategory = {
  category: "여행 테마",
  icon: "🎨",
  tags: [
    "가족여행",
    "혼자여행",
    "커플여행",
    "친구여행",
    "효도여행",
    "신혼여행",
    "배낭여행",
    "당일치기",
    "1박2일",
    "2박3일",
    "장기여행",
    "힐링",
    "휴양",
    "관광",
    "맛집투어",
    "카페투어",
    "쇼핑",
    "문화체험",
    "역사탐방",
    "자연경관",
    "등산",
    "트레킹",
    "해변",
    "스키",
    "온천",
    "축제",
    "공연관람",
    "미술관",
    "박물관",
    "야경",
    "일출",
    "일몰",
    "사진촬영",
    "인스타",
    "럭셔리",
    "가성비",
    "캠핑",
    "글램핑",
    "펜션",
    "호텔",
  ],
};

// 계절 태그
export const SEASON_TAGS: TagCategory = {
  category: "계절",
  icon: "🌸",
  tags: ["봄", "여름", "가을", "겨울", "벚꽃", "단풍", "눈", "피서"],
};

// 모든 태그 카테고리 (해외 제거됨)
export const ALL_TAG_CATEGORIES: TagCategory[] = [
  KOREA_REGION_TAGS,
  THEME_TAGS,
  SEASON_TAGS,
];

/**
 * 태그 검색 함수
 */
export function searchTags(query: string): string[] {
  if (!query.trim()) return [];

  const lowerQuery = query.toLowerCase().trim();
  const results: string[] = [];

  ALL_TAG_CATEGORIES.forEach((category) => {
    category.tags.forEach((tag) => {
      if (tag.toLowerCase().includes(lowerQuery)) {
        results.push(tag);
      }
    });
  });

  // 중복 제거 및 정렬
  return [...new Set(results)].slice(0, 20); // 최대 20개
}

/**
 * 카테고리별 태그 가져오기
 */
export function getTagsByCategory(categoryName: string): string[] {
  const category = ALL_TAG_CATEGORIES.find((c) => c.category === categoryName);
  return category ? category.tags : [];
}
