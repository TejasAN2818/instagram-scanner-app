import { useEffect, useState } from "react";
import axios from "axios";

export default function App() {

const [profiles, setProfiles] =
useState([]);

const [selectedFile, setSelectedFile] =
useState(null);

const [loading, setLoading] =
useState(false);

const [message, setMessage] =
useState("");

useEffect(() => {
loadProfiles();
}, []);

const loadProfiles = async () => {

try {

  const res = await axios.get(
    "http://localhost:8080/api/profiles"
  );

  setProfiles(res.data);

} catch (err) {

  console.log(err);
}

};

const uploadScreenshot = async () => {

if (!selectedFile) {

  alert("Please select screenshot");

  return;
}

try {

  setLoading(true);

  setMessage("");

  const formData =
    new FormData();

  formData.append(
    "file",
    selectedFile
  );

  const res = await axios.post(
    "http://localhost:8080/api/profiles/scan",
    formData,
    {
      headers: {
        "Content-Type":
          "multipart/form-data",
      },
    }
  );

  if (
    res.data ===
    "ALREADY_EXISTS"
  ) {

    setMessage(
      "⚠ Username already exists"
    );

    setLoading(false);

    return;
  }

  if (
    res.data ===
    "SUCCESS"
  ) {

    setMessage(
      "✅ Screenshot scanned successfully"
    );

    loadProfiles();

    setSelectedFile(null);

    setLoading(false);

    return;
  }

  setMessage(
    "⚠ Unknown response"
  );

  setLoading(false);

} catch (err) {

  console.log(err);

  setMessage(
    "❌ Upload failed"
  );

  setLoading(false);
}

};

return (


<div
  style={{
    minHeight: "100vh",
    background: "#f5f7fb",
    padding: 30,
    fontFamily: "Arial"
  }}
>

  {/* HEADER */}

  <div
    style={{
      marginBottom: 30
    }}
  >

    <h1
      style={{
        marginBottom: 10
      }}
    >
      Instagram Scanner Dashboard
    </h1>

    <p
      style={{
        color: "#666"
      }}
    >
      AI Powered Instagram Screenshot Scanner
    </p>

  </div>

  {/* UPLOAD SECTION */}

  <div
    style={{
      background: "#fff",
      padding: 20,
      borderRadius: 10,
      marginBottom: 30,
      boxShadow:
        "0 2px 10px rgba(0,0,0,0.08)"
    }}
  >

    <h3>
      Upload Instagram Screenshot
    </h3>

    <div
      style={{
        marginTop: 15,
        display: "flex",
        gap: 10,
        alignItems: "center",
        flexWrap: "wrap"
      }}
    >

      <input
        type="file"
        accept="image/*"
        onChange={(e) =>
          setSelectedFile(
            e.target.files[0]
          )
        }
      />

      <button
        onClick={
          uploadScreenshot
        }
        disabled={loading}
        style={{
          padding:
            "10px 20px",
          border: "none",
          borderRadius: 6,
          background:
            loading
              ? "#999"
              : "#007bff",
          color: "#fff",
          cursor: "pointer",
          fontWeight: "bold"
        }}
      >

        {loading
          ? "Scanning..."
          : "Scan Screenshot"}

      </button>

    </div>

    {/* FILE NAME */}

    {selectedFile && (

      <p
        style={{
          marginTop: 10,
          color: "#444"
        }}
      >
        Selected:
        {" "}
        {selectedFile.name}
      </p>
    )}

    {/* MESSAGE */}

    {message && (

      <div
        style={{
          marginTop: 15,
          padding: 10,
          borderRadius: 6,
          background:
            "#eef4ff",
          color: "#222"
        }}
      >
        {message}
      </div>
    )}

  </div>

  {/* TOTAL COUNT */}

  <div
    style={{
      marginBottom: 20,
      fontWeight: "bold",
      color: "#333"
    }}
  >
    Total Profiles:
    {" "}
    {profiles.length}
  </div>

  {/* EMPTY STATE */}

  {profiles.length === 0 && (

    <div
      style={{
        background: "#fff",
        padding: 30,
        borderRadius: 10,
        textAlign: "center",
        color: "#666"
      }}
    >
      No profiles scanned yet
    </div>
  )}

  {/* PROFILE GRID */}

  <div
    style={{
      display: "grid",
      gridTemplateColumns:
        "repeat(auto-fit, minmax(320px, 1fr))",
      gap: 20
    }}
  >

    {profiles.map((profile) => (

      <div
        key={profile.id}
        style={{
          background: "#fff",
          borderRadius: 12,
          padding: 20,
          boxShadow:
            "0 2px 10px rgba(0,0,0,0.08)"
        }}
      >

        {/* USERNAME */}

        <h2
          style={{
            marginBottom: 10,
            color: "#007bff"
          }}
        >
          @{profile.username}
        </h2>

        {/* FULL NAME */}

        <p>
          <strong>
            Full Name:
          </strong>
          {" "}
          {profile.fullName}
        </p>

        {/* BIO */}

        <p
          style={{
            marginTop: 10,
            whiteSpace:
              "pre-wrap"
          }}
        >
          <strong>
            Bio:
          </strong>
          {" "}
          {profile.bio}
        </p>

        {/* STATS */}

        <div
          style={{
            marginTop: 15,
            display: "grid",
            gridTemplateColumns:
              "1fr 1fr",
            gap: 10
          }}
        >

          <div
            style={{
              background:
                "#f7f9fc",
              padding: 10,
              borderRadius: 8
            }}
          >
            <strong>
              Followers
            </strong>

            <div>
              {profile.followers}
            </div>
          </div>

          <div
            style={{
              background:
                "#f7f9fc",
              padding: 10,
              borderRadius: 8
            }}
          >
            <strong>
              Following
            </strong>

            <div>
              {profile.followingCount}
            </div>
          </div>

          <div
            style={{
              background:
                "#f7f9fc",
              padding: 10,
              borderRadius: 8
            }}
          >
            <strong>
              Posts
            </strong>

            <div>
              {profile.posts}
            </div>
          </div>

          <div
            style={{
              background:
                "#f7f9fc",
              padding: 10,
              borderRadius: 8
            }}
          >
            <strong>
              Category
            </strong>

            <div>
              {profile.category}
            </div>
          </div>

        </div>

      </div>
    ))}

  </div>

</div>

);
}
