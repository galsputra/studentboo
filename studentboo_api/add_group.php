<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['course_id']) && isset($_POST['nama']) && isset($_POST['bobot'])) {

        $course_id = (int) $_POST['course_id'];
        $nama      = $_POST['nama'];
        $bobot     = (int) $_POST['bobot'];

        if ($nama == "") {
            echo json_encode(array("result" => "ERROR", "message" => "Nama kelompok wajib diisi"));
            die();
        }
        if ($bobot < 1 || $bobot > 100) {
            echo json_encode(array("result" => "ERROR", "message" => "Bobot harus 1 sampai 100"));
            die();
        }

        try {
            $stmt0 = $c->prepare("SELECT id FROM courses WHERE id = ?");
            $stmt0->bind_param("i", $course_id);
            $stmt0->execute();
            $result0 = $stmt0->get_result();
            if ($result0->num_rows == 0) {
                echo json_encode(array("result" => "ERROR", "message" => "Matkul tidak ditemukan"));
                die();
            }

            $stmt = $c->prepare("INSERT INTO grade_groups(course_id, nama, bobot) VALUES(?, ?, ?)");
            $stmt->bind_param("isi", $course_id, $nama, $bobot);
            $stmt->execute();

            $stmt2 = $c->prepare("SELECT LAST_INSERT_ID() AS id");
            $stmt2->execute();
            $result2  = $stmt2->get_result();
            $row      = $result2->fetch_assoc();
            $group_id = (int) $row['id'];

            echo json_encode(array("result" => "SUCCESS", "group_id" => $group_id));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Gagal menambah kelompok"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "Parameter kelompok belum lengkap"));
    }
?>