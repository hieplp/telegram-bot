import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useEffect, useState} from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import SearchBox from "@/pages/profile/list/_components/SearchBox";
import Profile from "@/shared/types/profile.t";
import ToastUtil from "@/shared/utils/toast.util";
import ProfileService from "@/services/profile.service";
import ProfileTable from "@/pages/profile/list/_components/ProfileTable";
import Pagination from "@/shared/layout-components/pagination";
import SearchParams from "@/pages/profile/list/_type/search-params";

const ProfileList = () => {

  const [searchParams, setSearchParams] = useState<SearchParams>({
    phoneNumber: "",
  });

  const [profiles, setProfiles] = useState<Profile[]>([])

  const [totalProfiles, setTotalProfiles] = useState(0)

  const [currentPage, setCurrentPage] = useState(1);

  const [loading, setLoading] = useState(false);

  useEffect(() => {
    handleSearch();
  }, [currentPage, searchParams.phoneNumber]);

  const handleSearch = () => {
    setLoading(true);
    ProfileService.getProfiles({
      pageNo: currentPage,
      pageSize: 10,
      ...searchParams
    })
      .then((data) => {
        setProfiles(data.list)
        setTotalProfiles(data.total)
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  const updateSearchParam = (key: string, value: string) => {
    setSearchParams({
      ...searchParams,
      [key]: value
    })
  }

  return (
    <Fragment>
      <Seo title={"Profiles"}/>
      <PageHeader
        currentPage={"Profiles"}
        activePage={"Profiles"}
        activePageLink={PathConst.PROFILE.LIST}
        mainPage={"Profile"}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            All profiles
          </div>

          <SearchBox
            refresh={handleSearch}
            searchParams={searchParams}
            updateSearchParam={updateSearchParam}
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
    </Fragment>
  )
}

ProfileList.layout = LayoutConst.CONTENT;

export default ProfileList;
