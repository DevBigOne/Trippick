import { localAxios } from "../utils/http-commons";

const local = localAxios();

// 댓글 작성
export const createComment = (planId: string, content: string, parentId: number | null = null) => {
  return local.post(`/plans/${planId}/comments`, { content, parentId });
};

// 댓글 목록 조회
export const getComments = (planId: string) => {
  return local.get(`/plans/${planId}/comments`);
};

// 댓글 삭제
export const deleteComment = (commentId: number) => {
  return local.delete(`/plans/comments/${commentId}`);
};

// 댓글 좋아요 토글
export const toggleCommentLike = (commentId: number) => {
  return local.post(`/plans/comments/${commentId}/like`);
};
