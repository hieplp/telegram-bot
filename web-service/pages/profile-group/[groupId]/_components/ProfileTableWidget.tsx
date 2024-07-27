import React, {useEffect, useState} from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import Profile from "@/shared/types/profile.t";
import ProfileService from "@/services/profile.service";
import ToastUtil from "@/shared/utils/toast.util";
import Pagination from "@/shared/layout-components/pagination";
import ProfileTable from "@/pages/profile-group/[groupId]/_components/ProfileTable";

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
interface SearchBoxProps {
  refresh?: () => void
}

const SearchBox = ({refresh}: SearchBoxProps) => {
  return (
    <div className="flex flex-wrap gap-2">

      <button
        className="ti-btn ti-btn-primary-full !py-1 !px-2 !text-[0.75rem]"
        onClick={refresh}
      >
        <i className="ri-refresh-line align-middle"></i>
        Refresh
      </button>
    </div>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface ProfileTableWidgetProps {
  groupId: string
}

export default function ProfileTableWidget({
                                             groupId
                                           }: ProfileTableWidgetProps) {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  const [profiles, setProfiles] = useState<Profile[]>([])

  const [totalProfiles, setTotalProfiles] = useState(0)

  const [currentPage, setCurrentPage] = useState(1);

  const [loading, setLoading] = useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    handleSearch();
  }, [currentPage])

  const handleSearch = () => {
    setLoading(true);
    ProfileService.getProfiles({
      pageNo: currentPage,
      pageSize: 10,
      groupId: groupId
    })
      .then((data) => {
        setProfiles(data.list)
        setTotalProfiles(data.total)
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Profiles
        </div>

        <SearchBox
          refresh={handleSearch}
        />
      </div>

      <div className="box-body !p-0">
        <ProfileTable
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
  );
}
