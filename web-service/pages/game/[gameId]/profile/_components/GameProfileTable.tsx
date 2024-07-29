import GameProfile from "@/shared/types/game-profile.t";
import Accordion from "@/shared/layout-components/accordions/accordion";
import React, {useState} from "react";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";
import ToastUtil from "@/shared/utils/toast.util";
import GameProfileService from "@/services/game-profile.service";

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface GameProfileFormProps {
  profile: GameProfile;
  disabled?: boolean;
  index: number;
  updateData: (idx: number, profile: GameProfile) => void
}

const GameProfileForm = ({
                           profile,
                           disabled,
                           index,
                           updateData
                         }: GameProfileFormProps) => {

  const [loading, setLoading] = useState(false)

  const onDataChange = (key: string, value: any) => {

    if (key === "queryId") {
      if (value.includes("query_id=")) {
        const queryId = value.match(/query_id=.*?"/);
        if (queryId) {
          value = queryId[0].slice(0, -1);
        }
      } else {
        const userString = value.match(/user=.*?"/);
        if (userString) {
          value = userString[0].slice(0, -1);
        }
      }
    }

    updateData(index, {
      ...profile,
      [key]: value
    })
  }

  const handleCreate = () => {

    if (!profile.profile.profileId) {
      return;
    }

    setLoading(true);
    GameProfileService.saveProfile(profile.game.gameId, {
      profileId: profile.profile.profileId,
      queryId: profile.queryId
    })
      .then(() => {
        ToastUtil.success("Profile saved successfully");
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false));
  }

  return (
    <div className="grid grid-cols-12 sm:gap-3 mb-4 px-3">
      <div className="col-span-12">
        <label htmlFor="name" className="form-label">
          Query Id
        </label>
        <textarea
          name="name"
          rows={3}
          className="form-control"
          placeholder="1234567890"
          value={profile.queryId ?? ""}
          onChange={(e) => onDataChange("queryId", e.target.value)}
          disabled={disabled}
        />
      </div>

      <div className="col-span-12">
        <LoadingButton
          loading={loading}
          label={"Save"}
          onClick={handleCreate}
          className="ti-btn-primary btn-wave ms-auto float-right"
        />
      </div>

    </div>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface GameProfileTableProps {
  profiles: GameProfile[];
  setProfiles: (profiles: GameProfile[]) => void;
  currentPage: number;
  disabled?: boolean;
}

export default function GameProfileTable({
                                           profiles,
                                           currentPage,
                                           setProfiles,
                                           disabled
                                         }: GameProfileTableProps) {


  const updateData = (index: number, profile: GameProfile) => {
    const newProfiles = [...profiles]
    newProfiles[index] = profile
    setProfiles(newProfiles)
  }

  return (
    <div className="hs-accordion-group">
      {profiles.map((profile, index) => (
        <Accordion
          key={profile.profile.profileId}
          title={`${profile.profile.phoneNumber}`}
        >
          <GameProfileForm
            profile={profile}
            disabled={disabled}
            updateData={updateData}
            index={index}
          />
        </Accordion>
      ))}
    </div>
  )
}
