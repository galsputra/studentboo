<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['nama']) && isset($_POST['email']) && isset($_POST['password'])) {

        $nama     = $_POST['nama'];
        $email    = $_POST['email'];
        $password = $_POST['password'];

        if ($nama == "" || $email == "" || $password == "") {
            echo json_encode(array("result" => "ERROR", "message" => "Semua field wajib diisi"));
            die();
        }

        try {
            $sql  = "SELECT id FROM users WHERE email = ?";
            $stmt = $c->prepare($sql);
            $stmt->bind_param("s", $email);
            $stmt->execute();
            $result = $stmt->get_result();

            if ($result->num_rows > 0) {
                echo json_encode(array("result" => "ERROR", "message" => "Email sudah terdaftar"));
                die();
            }

            $sql2  = "INSERT INTO users(nama, email, password) VALUES(?, ?, ?)";
            $stmt2 = $c->prepare($sql2);
            $stmt2->bind_param("sss", $nama, $email, $password);
            $stmt2->execute();

            echo json_encode(array("result" => "SUCCESS"));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Registrasi gagal, coba lagi"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "nama, email, dan password wajib dikirim"));
    }
?>