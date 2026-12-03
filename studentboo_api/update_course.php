<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['course_id']) && isset($_POST['nama']) && isset($_POST['sks'])
        && isset($_POST['jumlah_pertemuan']) && isset($_POST['target_nisbi'])
        && isset($_POST['batas_lemah']) && isset($_POST['batas_aman'])) {

        $course_id        = (int) $_POST['course_id'];
        $nama             = $_POST['nama'];
        $sks              = (int) $_POST['sks'];
        $jumlah_pertemuan = (int) $_POST['jumlah_pertemuan'];
        $target_nisbi     = $_POST['target_nisbi'];
        $batas_lemah      = (int) $_POST['batas_lemah'];
        $batas_aman       = (int) $_POST['batas_aman'];

        if ($nama == "") {
            echo json_encode(array("result" => "ERROR", "message" => "Nama matkul wajib diisi"));
            die();
        }
        if ($batas_lemah <= 0 || $batas_lemah >= $batas_aman || $batas_aman > 100) {
            echo json_encode(array("result" => "ERROR", "message" => "Batas harus: 0 < batas lemah < batas aman <= 100"));
            die();
        }
        if ($jumlah_pertemuan < 1 || $jumlah_pertemuan > 30) {
            echo json_encode(array("result" => "ERROR", "message" => "Jumlah pertemuan harus 1 sampai 30"));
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

            $sql  = "UPDATE courses
                     SET nama = ?, sks = ?, jumlah_pertemuan = ?, target_nisbi = ?,
                         batas_lemah = ?, batas_aman = ?
                     WHERE id = ?";
            $stmt = $c->prepare($sql);
            $stmt->bind_param("siisiii", $nama, $sks, $jumlah_pertemuan, $target_nisbi,
                              $batas_lemah, $batas_aman, $course_id);
            $stmt->execute();

            echo json_encode(array("result" => "SUCCESS"));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Gagal mengubah matkul"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "Parameter matkul belum lengkap"));
    }
?>