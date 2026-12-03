
"use client";

// 채널 메인 페이지
import { useMemo, useState } from "react";
import { useParams, useRouter } from "next/navigation";
import styles from "./channelNo.module.css";

// 게시글 카테고리 타입
interface Category {
  categoryNo: number;
  categoryName: string;
}

// 게시글 타입
interface ChannelPost {
  boardNo: number;
  categoryNo: number;
  categoryName: string;
  title: string;
  userName: string;
  createdAt: string;
  viewCount: number;
  likeCount: number;
  commentCount: number;
  isNotice: boolean;
}

// 임시 카테고리 목록
// 실제 API 연결 시 DB 데이터로 교체
const SAMPLE_CATEGORIES: Category[] = [
  { categoryNo: 1, categoryName: "공지사항" },
  { categoryNo: 2, categoryName: "자유게시판" },
  { categoryNo: 3, categoryName: "질문게시판" },
];

// 임시 게시글 목록
// 실제 API 연결 시 DB 데이터로 교체
const SAMPLE_POSTS: ChannelPost[] = [
  {
    boardNo: 1,
    categoryNo: 1,
    categoryName: "공지사항",
    title: "채널 이용 안내입니다.",
    userName: "관리자",
    createdAt: "2026-12-01",
    viewCount: 125,
    likeCount: 12,
    commentCount: 3,
    isNotice: true,
  },
  {
    boardNo: 2,
    categoryNo: 2,
    categoryName: "자유게시판",
    title: "안녕하세요! 처음 인사드립니다.",
    userName: "회원1",
    createdAt: "2026-12-02",
    viewCount: 34,
    likeCount: 5,
    commentCount: 2,
    isNotice: false,
  },
  {
    boardNo: 3,
    categoryNo: 3,
    categoryName: "질문게시판",
    title: "궁금한 점이 있습니다.",
    userName: "회원2",
    createdAt: "2026-12-03",
    viewCount: 18,
    likeCount: 2,
    commentCount: 1,
    isNotice: false,
  },
];

// 채널 메인 페이지
export default function ChannelDetailPage() {
  const router = useRouter();

  // URL에서 채널 번호 가져오기
  // 예: /main/channels/5 -> channelNo = "5"
  const params = useParams<{ channelNo: string }>();
  const channelNo = params.channelNo;

  // 선택한 카테고리 (0: 전체)
  const [selectedCategory, setSelectedCategory] = useState(0);

  // 게시글 검색어
  const [search, setSearch] = useState("");

  // 게시글 정렬 기준
  const [sort, setSort] = useState<"recent" | "popular">("recent");

  // 임시 채널 정보
  // 나중에 GET /api/channels/{channelNo}로 조회
  const channel = {
    channelNo,
    channelName: "채널 이름",
    description:
      "이곳은 채널의 소개와 설명이 표시되는 영역입니다.",
    thumbnail: null as string | null,
    subscriberCount: 128,
    postCount: SAMPLE_POSTS.length,
  };

  // 카테고리 및 검색 조건에 따른 게시글 목록
  const filteredPosts = useMemo(() => {
    const keyword = search.trim().toLowerCase();

    return SAMPLE_POSTS.filter((post) => {
      const matchesCategory =
        selectedCategory === 0 ||
        post.categoryNo === selectedCategory;

      const matchesSearch =
        post.title.toLowerCase().includes(keyword);

      return matchesCategory && matchesSearch;
    }).sort((a, b) => {
      // 공지사항을 항상 위에 표시
      if (a.isNotice !== b.isNotice) {
        return a.isNotice ? -1 : 1;
      }

      // 인기순: 추천 수 기준
      if (sort === "popular") {
        return b.likeCount - a.likeCount;
      }

      // 최신순: 작성일 기준
      return (
        new Date(b.createdAt).getTime() -
        new Date(a.createdAt).getTime()
      );
    });
  }, [selectedCategory, search, sort]);

  return (
    <main className={styles.page}>
      <div className={styles.container}>

        {/* 채널 목록으로 돌아가기 */}
        <button
          type="button"
          className={styles.backButton}
          onClick={() => router.push("/main/channels")}
        >
          ← 전체 채널
        </button>

        {/* 채널 배너 및 기본 정보 */}
        <section className={styles.channelHeader}>

          {/* 배너 이미지 영역 */}
          <div className={styles.banner}>
            <span>CHANNEL</span>
          </div>

          <div className={styles.channelProfile}>

            {/* 채널 썸네일 */}
            <div className={styles.thumbnail}>
              {channel.thumbnail ? (
                <img
                  src={channel.thumbnail}
                  alt={`${channel.channelName} 썸네일`}
                  className={styles.thumbnailImage}
                />
              ) : (
                <span>
                  {channel.channelName.charAt(0)}
                </span>
              )}
            </div>

            {/* 채널 이름 및 설명 */}
            <div className={styles.channelInfo}>
              <h1>{channel.channelName}</h1>

              <div className={styles.channelStats}>
                <span>
                  구독자{" "}
                  {channel.subscriberCount.toLocaleString()}명
                </span>

                <span>
                  게시글{" "}
                  {channel.postCount.toLocaleString()}개
                </span>
              </div>

              <p>{channel.description}</p>
            </div>

            {/* 구독 기능은 백엔드 구현 후 연결 */}
            <div className={styles.channelActions}>
              <button
                type="button"
                className={styles.subscribeButton}
                disabled
                title="구독 기능은 준비 중입니다."
              >
                구독하기
              </button>
            </div>
          </div>
        </section>

        {/* 게시글 영역 */}
        <section className={styles.boardSection}>

          {/* 카테고리 메뉴 */}
          <div className={styles.categoryBar}>
            <button
              type="button"
              className={
                selectedCategory === 0
                  ? styles.categoryActive
                  : styles.categoryButton
              }
              onClick={() => setSelectedCategory(0)}
            >
              전체
            </button>

            {SAMPLE_CATEGORIES.map((category) => (
              <button
                key={category.categoryNo}
                type="button"
                className={
                  selectedCategory === category.categoryNo
                    ? styles.categoryActive
                    : styles.categoryButton
                }
                onClick={() =>
                  setSelectedCategory(category.categoryNo)
                }
              >
                {category.categoryName}
              </button>
            ))}
          </div>

          {/* 게시글 목록 제목 */}
          <div className={styles.boardHeader}>
            <div>
              <h2>게시글</h2>

              <p>
                총 {filteredPosts.length}개의 게시글
              </p>
            </div>

            {/* 글쓰기는 게시글 API 구현 후 연결 */}
            <button
              type="button"
              className={styles.writeButton}
              disabled
              title="게시글 작성 기능은 준비 중입니다."
            >
              ＋ 글쓰기
            </button>
          </div>

          {/* 검색 및 정렬 */}
          <div className={styles.boardToolbar}>
            <input
              type="search"
              className={styles.searchInput}
              value={search}
              onChange={(event) =>
                setSearch(event.target.value)
              }
              placeholder="게시글 제목 검색..."
              aria-label="게시글 검색"
            />

            <div className={styles.sortGroup}>
              <button
                type="button"
                className={
                  sort === "recent"
                    ? styles.sortActive
                    : styles.sortButton
                }
                onClick={() => setSort("recent")}
              >
                최신순
              </button>

              <button
                type="button"
                className={
                  sort === "popular"
                    ? styles.sortActive
                    : styles.sortButton
                }
                onClick={() => setSort("popular")}
              >
                인기순
              </button>
            </div>
          </div>

          {/* 게시글 목록 */}
          {filteredPosts.length === 0 ? (
            <div className={styles.emptyState}>
              <div className={styles.emptyIcon}>▤</div>
              <h3>
                {search.trim()
                  ? "검색 결과가 없습니다."
                  : "등록된 게시글이 없습니다."}
              </h3>
              <p>
                {search.trim()
                  ? "다른 검색어로 찾아보세요."
                  : "아직 작성된 게시글이 없습니다."}
              </p>
            </div>
          ) : (
            <div className={styles.postList}>
              {filteredPosts.map((post) => (
                <article
                  key={post.boardNo}
                  className={styles.postItem}
                >
                  <div className={styles.postMain}>
                    <div className={styles.postTitleRow}>
                      {post.isNotice && (
                        <span className={styles.noticeBadge}>
                          공지
                        </span>
                      )}

                      <h3>{post.title}</h3>

                      {post.commentCount > 0 && (
                        <span className={styles.commentCount}>
                          [{post.commentCount}]
                        </span>
                      )}
                    </div>

                    <div className={styles.postMeta}>
                      <span>{post.categoryName}</span>
                      <span>{post.userName}</span>
                      <span>{post.createdAt}</span>
                    </div>
                  </div>

                  <div className={styles.postStats}>
                    <span>조회 {post.viewCount}</span>
                    <span>추천 {post.likeCount}</span>
                  </div>
                </article>
              ))}
            </div>
          )}

          {/* 임시 데이터 안내 */}
          <p className={styles.previewNotice}>
            현재 화면은 임시 데이터로 구성되어 있으며,
            채널 상세 API와 게시글 API를 연결할 예정입니다.
          </p>
        </section>
      </div>
    </main>
  );
}
