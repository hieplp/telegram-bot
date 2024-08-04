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
import SearchParams from "@/pages/game/[gameId]/tdata/_type/search-params";

const GameProfileTData = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const [profiles, setProfiles] = useState<GameProfile[]>([]);

  const [totalProfiles, setTotalProfiles] = useState(0)

  const [currentPage, setCurrentPage] = useState(1);

  const [loading, setLoading] = useState(false);

  const [isSaving, setIsSaving] = useState(false);

  const [processingPage, setProcessingPage] = useState(1);

  const [searchParams, setSearchParams] = useState<SearchParams>({
    phoneNumber: "",
  });

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter();

  const gameId = router.query.gameId as string;

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    if (!gameId) {
      return;
    }
    handleSearch();
  }, [gameId, currentPage, searchParams.phoneNumber]);

  useEffect(() => {
    if (!isSaving) {
      return;
    }
    handleSaveAll().then(() => {
      if (currentPage >= Math.ceil(totalProfiles / 10)) {
        setIsSaving(false);
        return
      }
      setCurrentPage(currentPage + 1);
    });
  }, [isSaving, processingPage])

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleSearch = () => {
    if (!gameId) {
      return;
    }
    setLoading(true);
    GameProfileService.getProfiles(gameId, {
      pageNo: currentPage,
      pageSize: 10,
      ...searchParams
    })
      .then((data) => {

        // Format the data
        const now = new Date();
        const list = data.list.map((profile: GameProfile) => {

          // If lastModified is less than 1 day, set status to "done"
          const lastModified = new Date(profile.lastModifiedAt || 0);
          const diff = now.getTime() - lastModified.getTime();
          if (profile.queryId) {
            if (diff < 24 * 60 * 60 * 1000) {
              profile.status = "done";
            } else {
              profile.status = "require-update";
            }
          } else {
            profile.status = "pending";
          }

          return profile;
        });


        setProfiles(() => [...data.list])
        setTotalProfiles(() => data.total)
        if (isSaving) {
          setProcessingPage(() => currentPage);
        }
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  const handleSaveAll = async () => {
    setLoading(true);
    setIsSaving(true);
    for (const idx in profiles) {
      const profile = profiles[idx];
      const profileId = profile.profile?.profileId;
      await handleSave(idx, profileId);
    }
    setLoading(false);
  }

  const handleSave = async (idx: any, profileId?: string) => {
    // Skip if the profile is already done
    if (profiles[idx].status === "done") {
      return;
    }

    // Update the status of the profile to processing
    profiles[idx].status = "processing";
    setProfiles(() => [...profiles]);

    // Save the profile
    await GameProfileService.saveTData(gameId, profileId)
      .then(() => {
        profiles[idx].status = "done";
        setProfiles(() => [...profiles]);
        console.log("Profile saved successfully", idx, profiles[idx]);
      })
      .catch((error) => {
        profiles[idx].status = "error";
        setProfiles(() => [...profiles]);
        console.error("Profile save error", idx, profiles[idx], error);
      })
  }

  const updateSearchParam = (key: string, value: string) => {
    setSearchParams({
      ...searchParams,
      [key]: value
    })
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

          <div>
            <input
              className="form-control form-control-sm"
              type="text"
              placeholder="Search Here"
              aria-label=".form-control-sm example"
              value={searchParams.phoneNumber}
              onChange={(e) => updateSearchParam("phoneNumber", e.target.value)}
            />
          </div>

          <div className="flex flex-wrap gap-2">
            <button
              className="ti-btn ti-btn-primary-full !py-1 !px-2 !text-[0.75rem]"
              onClick={() => setIsSaving(true)}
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
