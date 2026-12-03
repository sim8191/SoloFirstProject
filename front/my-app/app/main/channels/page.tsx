
"use client";

// 채널 목록 페이지
import { useEffect, useMemo, useState } from "react";
import { useRouter } from "next/navigation";
import styles from "./channels.module.css";

// 채널 목록 데이터 타입
interface Channel {
  channelNo: number;
  channelName: string;
  description: string;
  thumbnail: string | null;
  subscriberCount: number;
  createdAt: string;
}

// 전체 채널 목록 페이지
export default function ChannelsPage() {
  // 채널 검색어
  const [search, setSearch] = useState("");

  // 채널 정렬 기준
  const [sort, setSort] = useState<"popular" | "recent">("popular");

  // 페이지 이동을 위한 Router
  const router = useRouter();

  // 로그인 여부 (null: 확인 중)
  const [isLoggedIn, setIsLoggedIn] = useState<boolean | null>(null);

  // DB에서 조회한 채널 목록
  const [channels, setChannels] = useState<Channel[]>([]);

  // 채널 목록 로딩 상태
  const [isLoading, setIsLoading] = useState(true);

  // 채널 목록 조회 오류
  const [channelError, setChannelError] = useState<string | null>(null);

  // 페이지 접속 시 로그인 상태 확인
  useEffect(() => {
    const checkLogin = async () => {
      try {
        const response = await fetch(
          `${process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8081"}/api/member/me`,
          {
            method: "GET",
            credentials: "include",
          }
        );

        // 회원 정보 조회 성공 시 로그인 상태로 처리
        setIsLoggedIn(response.ok);
      } catch (error) {
        console.error("로그인 상태 확인 실패:", error);
        setIsLoggedIn(false);
      }
    };

    checkLogin();
  }, []);

  // 페이지에 처음 접속했을 때 채널 목록 조회
  useEffect(() => {
    const selectChannelList = async () => {
      try {
        setIsLoading(true);
        setChannelError(null);

        const response = await fetch(
          `${process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8081"}/api/channels`,
          {
            method: "GET",
            credentials: "include",
          }
        );

        if (!response.ok) {
          throw new Error("채널 목록을 불러오지 못했습니다.");
        }

        const channelList: Channel[] = await response.json();

        // 조회한 채널 목록 저장
        setChannels(channelList);

      } catch (error) {
        console.error("채널 목록 조회 실패:", error);

        setChannelError("채널 목록을 불러오는 중 오류가 발생했습니다.");

      } finally {
        setIsLoading(false);
      }
    };

    selectChannelList();
  }, []);

  // 검색어와 정렬 기준을 적용한 목록
  const filteredChannels = useMemo(() => {
    const keyword = search.trim().toLowerCase();

    return channels.filter((channel) => {
      return (
        channel.channelName.toLowerCase().includes(keyword) ||
        channel.description.toLowerCase().includes(keyword)
      );
    }).sort((a, b) => {
      if (sort === "popular") {
        return b.subscriberCount - a.subscriberCount;
      }

      return (
        new Date(b.createdAt).getTime() -
        new Date(a.createdAt).getTime()
      );
    });
  }, [channels, search, sort]);

  return (
    <main className={styles.page}>
      <div className={styles.container}>
        {/* 페이지 제목 및 채널 생성 이동 */}
        <section className={styles.pageHeader}>
          <div>
            <h1 className={styles.title}>전체 채널</h1>
            <p className={styles.description}>
              관심 있는 채널을 찾아 다양한 이야기를 나눠보세요.
            </p>
          </div>

          {/* 로그인 회원만 채널 생성 페이지 이동 가능 */}
          <button
            type="button"
            className={styles.createButton}
            disabled={isLoggedIn !== true}
            title={
              isLoggedIn === null
                ? "로그인 상태 확인 중"
                : !isLoggedIn
                  ? "로그인 후 채널을 만들 수 있습니다."
                  : "채널 생성 페이지로 이동"
            }
            onClick={() => router.push("/main/channels/create")}
          >
            <span>＋</span>
            채널 만들기
          </button>
        </section>

        {/* 채널 검색 */}
        <section className={styles.searchSection}>
          <input
            type="search"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder="채널 이름이나 설명 검색..."
            className={styles.searchInput}
            aria-label="채널 검색"
          />
        </section>

        {/* 채널 목록 */}
        <section className={styles.channelSection}>
          <div className={styles.sectionHeader}>
            <div className={styles.sectionTitle}>
              <h2>채널 둘러보기</h2>
              <span className={styles.count}>
                {filteredChannels.length}
              </span>
            </div>

            {/* 채널 정렬 */}
            <div className={styles.sortGroup}>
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
            </div>
          </div>

          {/* 채널이 없거나 검색 결과가 없는 경우 */}
          {/* 채널 목록 로딩, 오류 및 데이터 표시 */}
          {isLoading ? (
            <div className={styles.emptyState}>
              <p>채널 목록을 불러오는 중입니다...</p>
            </div>
          ) : channelError ? (
            <div className={styles.emptyState}>
              <p>{channelError}</p>
            </div>
          ) : filteredChannels.length === 0 ? (
            <div className={styles.emptyState}>
              <div className={styles.emptyIcon}>▤</div>

              <h3>
                {search.trim()
                  ? "검색 결과가 없습니다."
                  : "아직 등록된 채널이 없습니다."}
              </h3>

              <p>
                {search.trim()
                  ? "다른 검색어로 다시 찾아보세요."
                  : "채널 목록 API를 연결하면 이곳에 채널이 표시됩니다."}
              </p>
            </div>
          ) : (
            /* 등록된 채널 카드 */
            <div className={styles.channelGrid}>
              {filteredChannels.map((channel) => (
                <article
                  key={channel.channelNo}
                  className={styles.channelCard}
                  onClick={() =>
                    router.push(`/main/channels/${channel.channelNo}`)
                  }
                >
                  <div className={styles.channelThumbnail}>
                    {channel.thumbnail ? (
                      <img
                        src={channel.thumbnail}
                        alt=""
                        className={styles.thumbnailImage}
                      />
                    ) : (
                      <span>
                        {channel.channelName.charAt(0)}
                      </span>
                    )}
                  </div>

                  <div className={styles.channelInfo}>
                    <h3>{channel.channelName}</h3>
                    <p>{channel.description}</p>

                    <span className={styles.subscriberCount}>
                      구독자{" "}
                      {channel.subscriberCount.toLocaleString()}명
                    </span>
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>
      </div>
    </main>
  );
}
