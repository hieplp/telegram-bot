import LayoutConst from "@/shared/constants/LayoutConst";
import React, {Fragment, useEffect, useState} from "react";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import AddIcon from "@/shared/layout-components/icon/AddIcon";
import GameProfileTable from "@/pages/game/[gameId]/tdata/_components/GameProfileTable";
import GameProfile from "@/shared/types/game-profile.t";
import {useRouter} from "next/router";
import GameProfileService from "@/services/game-profile.service";
import ToastUtil from "@/shared/utils/toast.util";
import Pagination from "@/shared/layout-components/pagination";

const GameProfileTData = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const [profiles, setProfiles] = useState<GameProfile[]>([]);

  const [totalProfiles, setTotalProfiles] = useState(0)

  const [currentPage, setCurrentPage] = useState(1);

  const [loading, setLoading] = useState(false);

  const [processingProfileId, setProcessingProfileId] = useState<string | undefined>();
  const [processingProfileIndex, setProcessingProfileIndex] = useState<number | undefined>();

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter();

  const gameId = router.query.gameId as string;

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    if (!gameId) {
      return;
    }
    handleSearch();
  }, [gameId]);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleSearch = () => {
    if (!gameId) {
      return;
    }

    setLoading(true);
    GameProfileService.getProfiles(gameId, {
      pageNo: currentPage,
      pageSize: 10,
    })
      .then((data) => {
        setProfiles(() => data.list)
        setTotalProfiles(() => data.total)
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  const handleSaveAll = async () => {
    setLoading(true);
    for (const idx in profiles) {
      const profile = profiles[idx];
      const profileId = profile.profile?.profileId;
      setProcessingProfileId(() => profileId);
      setProcessingProfileIndex(() => parseInt(idx + 1 + ((currentPage - 1) * 10)));
      await GameProfileService.saveTData(gameId, profileId)
      // wait for 1 second before moving to the next profile
      await new Promise(resolve => setTimeout(resolve, 1000))
    }

    if (currentPage >= Math.ceil(totalProfiles / 10)) {
      return
    }

    // wait for 1 second before moving to the next page
    await new Promise(resolve => setTimeout(resolve, 1000))

    setCurrentPage(currentPage => currentPage + 1);
    handleSearch();
    await handleSaveAll();
  }

  return (
    <Fragment>
      <Seo title={"Game Profiles"}/>
      <PageHeader
        currentPage={"Profiles"}
        mainPage={"Profiles"}
        activePage={"Games"}
        activePageLink={PathConst.GAME.LIST}
      />

      <FullWidthLayout>

        <div className="box-header justify-between">
          <div className="box-title">
            Profiles
          </div>

          <div className="flex flex-wrap gap-2">
            <button
              className="ti-btn ti-btn-primary-full !py-1 !px-2 !text-[0.75rem]"
              onClick={handleSaveAll}
            >
              <AddIcon/>
              Save
            </button>
          </div>
        </div>

        <div className="box-body !p-0">
          <GameProfileTable
            profiles={profiles}
            currentPage={currentPage}
            processingProfileId={processingProfileId}
            processingProfileIndex={processingProfileIndex}
          />
        </div>

        <div className="box-footer border-t-0">
          <Pagination
            total={totalProfiles}
            currentPage={currentPage}
            setCurrentPage={setCurrentPage}
            pageSize={10}
          />
        </div>

      </FullWidthLayout>

    </Fragment>
  )
}

GameProfileTData.layout = LayoutConst.CONTENT;

export default GameProfileTData;
